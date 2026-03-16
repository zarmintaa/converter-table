package converter.table.service.impl;



import converter.table.dto.response.*;
import converter.table.entity.*;
import converter.table.repository.*;
import converter.table.service.ImportDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportDataServiceImpl implements ImportDataService {

    private final ImportSessionRepository sessionRepo;
    private final ImportSessionRowRepository sessionRowRepo;
    private final ImportTableConfigRepository tableConfigRepo;
    private final ImportColumnConfigRepository columnConfigRepo;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    private static final int SESSION_EXPIRE_HOURS = 1;
    private static final int MAX_PREVIEW_ROWS = 10;
    private static final int BATCH_CHUNK_SIZE = 1000; // insert per 1000 baris

    // =====================
    // UPLOAD & VALIDATE
    // =====================

    @Transactional
    public UploadResponse uploadFile(String tableCode, MultipartFile file) {
        List<Map<String, Object>> rows = parseFile(file);
        return processUpload(tableCode, rows);
    }

    @Transactional
    public UploadResponse uploadJson(String tableCode, List<Map<String, Object>> rows) {
        return processUpload(tableCode, rows);
    }

    private UploadResponse processUpload(String tableCode, List<Map<String, Object>> rows) {
        // Ambil config
        ImportTableConfig tableConfig = tableConfigRepo.findByCodeAndIsActiveTrue(tableCode)
                .orElseThrow(() -> new RuntimeException("Table config tidak ditemukan: " + tableCode));
        List<ImportColumnConfig> columns = columnConfigRepo.findByTableConfig_Code(tableCode);

        // Validasi semua baris
        List<ImportSessionRow> sessionRows = new ArrayList<>();
        List<ValidationErrorDetail> allErrors = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            List<ValidationErrorDetail> rowErrors = validateRow(i + 1, row, columns);
            allErrors.addAll(rowErrors);

            sessionRows.add(ImportSessionRow.builder()
                    .rowIndex(i + 1)
                    .rowData(toJson(row))
                    .isValid(rowErrors.isEmpty())
                    .errorDetail(rowErrors.isEmpty() ? null : toJson(rowErrors))
                    .build());
        }

        // Unique check antar baris
        allErrors.addAll(validateUniqueness(rows, columns));

        // Hitung summary
        int invalidRows = (int) allErrors.stream()
                .map(ValidationErrorDetail::getRowIndex)
                .distinct().count();
        int validRows = rows.size() - invalidRows;
        boolean isValid = allErrors.isEmpty();

        // Simpan session
        String sessionId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        ImportSession session = ImportSession.builder()
                .sessionId(sessionId)
                .tableCode(tableCode)
                .status("PENDING")
                .totalRows(rows.size())
                .validRows(validRows)
                .invalidRows(invalidRows)
                .isValid(isValid)
                .createdAt(now)
                .expiredAt(now.plusHours(SESSION_EXPIRE_HOURS))
                .build();

        sessionRepo.save(session);

        // Simpan rows dengan sessionId
        sessionRows.forEach(r -> r.setSessionId(sessionId));
        sessionRowRepo.saveAll(sessionRows);

        // Build preview (max 10 baris)
        List<PreviewRow> preview = buildPreview(sessionRows, allErrors);

        return UploadResponse.builder()
                .sessionId(sessionId)
                .tableCode(tableCode)
                .tableName(tableConfig.getTableName())
                .totalRows(rows.size())
                .validRows(validRows)
                .invalidRows(invalidRows)
                .isValid(isValid)
                .preview(preview)
                .errors(allErrors)
                .expiredAt(now.plusHours(SESSION_EXPIRE_HOURS)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                .build();
    }

    // =====================
    // EXECUTE / INSERT
    // =====================

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public ExecuteImportResponse execute(String sessionId) {
        ImportSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session tidak ditemukan: " + sessionId));

        if (!"PENDING".equals(session.getStatus())) {
            throw new RuntimeException("Session sudah " + session.getStatus());
        }
        if (LocalDateTime.now().isAfter(session.getExpiredAt())) {
            throw new RuntimeException("Session sudah expired");
        }
        if (!session.isValid()) {
            throw new RuntimeException("Data tidak valid, import dibatalkan. Total error: "
                    + session.getInvalidRows() + " baris");
        }

        ImportTableConfig tableConfig = tableConfigRepo.findByCodeAndIsActiveTrue(session.getTableCode())
                .orElseThrow(() -> new RuntimeException("Table config tidak ditemukan"));

        List<ImportColumnConfig> columns = columnConfigRepo.findByTableConfig_Code(session.getTableCode());
        String schemaName = tableConfig.getSchemaConfig().getSchemaName();
        String tableName  = tableConfig.getTableName();

        List<String> colNames = columns.stream()
                .map(ImportColumnConfig::getColumnName)
                .toList();

        String colList   = String.join(", ", colNames);
        String paramList = String.join(", ", Collections.nCopies(colNames.size(), "?"));
        String sql       = String.format("INSERT INTO %s.%s (%s) VALUES (%s)",
                schemaName, tableName, colList, paramList);

        int totalInserted = 0;
        int page = 0; // <-- GANTI offset jadi page

        while (true) {
            List<ImportSessionRow> chunk = sessionRowRepo.findChunk(
                    sessionId, PageRequest.of(page, BATCH_CHUNK_SIZE)); // <-- pakai page langsung

            if (chunk.isEmpty()) break;

            jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(@NonNull PreparedStatement ps, int i) throws SQLException {
                    Map<String, Object> data = fromJson(chunk.get(i).getRowData());
                    for (int j = 0; j < colNames.size(); j++) {
                        ps.setObject(j + 1, data.get(colNames.get(j)));
                    }
                }

                @Override
                public int getBatchSize() {
                    return chunk.size();
                }
            });

            totalInserted += chunk.size();
            page++; // <-- increment page, bukan offset
            log.info("Progress insert: {}/{}", totalInserted, session.getTotalRows());

            if (chunk.size() < BATCH_CHUNK_SIZE) break; // <-- kalau chunk terakhir, stop
        }

        // Update status & hapus rows
        session.setStatus("EXECUTED");
        sessionRepo.save(session);
        sessionRowRepo.deleteBySessionId(sessionId);

        return ExecuteImportResponse.builder()
                .sessionId(sessionId)
                .tableCode(session.getTableCode())
                .tableName(tableName)
                .schemaName(schemaName)
                .totalInserted(totalInserted)
                .build();
    }


    // =====================
    // CANCEL SESSION
    // =====================

    @Transactional
    public void cancel(String sessionId) {
        ImportSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session tidak ditemukan: " + sessionId));
        session.setStatus("CANCELLED");
        sessionRepo.save(session);
        sessionRowRepo.deleteBySessionId(sessionId);
    }

    // =====================
    // CLEANSING (dipanggil Scheduler)
    // =====================

    @Transactional
    public void cleanExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();
        List<ImportSession> expired = sessionRepo.findExpiredSessions(now);
        if (expired.isEmpty()) return;

        List<String> ids = expired.stream().map(ImportSession::getSessionId).toList();
        sessionRowRepo.deleteBySessionIdIn(ids);
        sessionRepo.deleteExpiredSessions(now);
        log.info("Cleansing: {} expired session(s) deleted", ids.size());
    }

    // =====================
    // VALIDATION HELPERS
    // =====================

    private List<ValidationErrorDetail> validateRow(int rowIndex, Map<String, Object> row,
                                                    List<ImportColumnConfig> columns) {
        List<ValidationErrorDetail> errors = new ArrayList<>();

        for (ImportColumnConfig col : columns) {
            Object value = row.get(col.getColumnName());

            // Required
            if (col.getIsRequired() && (value == null || value.toString().isBlank())) {
                errors.add(error(rowIndex, col.getColumnName(), value, "Kolom wajib diisi"));
                continue;
            }
            if (value == null) continue;

            String strVal = value.toString().trim();

            // Max length
            if (col.getMaxLength() != null && strVal.length() > col.getMaxLength()) {
                errors.add(error(rowIndex, col.getColumnName(), value,
                        "Melebihi panjang maksimal " + col.getMaxLength()));
            }

            // Data type
            switch (col.getDataType()) {
                case NUMBER -> {
                    try { Double.parseDouble(strVal); }
                    catch (NumberFormatException e) {
                        errors.add(error(rowIndex, col.getColumnName(), value, "Harus berupa angka"));
                    }
                }
                case DATE -> {
                    try {
                        String fmt = col.getDateFormat() != null ? col.getDateFormat() : "dd/MM/yyyy";
                        new SimpleDateFormat(fmt).parse(strVal);
                    } catch (Exception e) {
                        errors.add(error(rowIndex, col.getColumnName(), value,
                                "Format tanggal tidak valid, gunakan: " + col.getDateFormat()));
                    }
                }
                case BOOLEAN -> {
                    if (!strVal.equalsIgnoreCase("true") && !strVal.equalsIgnoreCase("false")
                            && !strVal.equals("1") && !strVal.equals("0")) {
                        errors.add(error(rowIndex, col.getColumnName(), value,
                                "Harus berupa true/false atau 1/0"));
                    }
                }
                default -> { /* STRING, tidak perlu validasi tipe */ }
            }
        }
        return errors;
    }

    private List<ValidationErrorDetail> validateUniqueness(List<Map<String, Object>> rows,
                                                           List<ImportColumnConfig> columns) {
        List<ValidationErrorDetail> errors = new ArrayList<>();
        for (ImportColumnConfig col : columns) {
            if (!col.getIsUnique()) continue;
            Map<Object, List<Integer>> valueIndex = new LinkedHashMap<>();
            for (int i = 0; i < rows.size(); i++) {
                Object val = rows.get(i).get(col.getColumnName());
                if (val == null) continue;
                valueIndex.computeIfAbsent(val, k -> new ArrayList<>()).add(i + 1);
            }
            valueIndex.forEach((val, indices) -> {
                if (indices.size() > 1) {
                    indices.forEach(idx -> errors.add(error(idx, col.getColumnName(), val,
                            "Nilai duplikat ditemukan di baris: " + indices)));
                }
            });
        }
        return errors;
    }

    private ValidationErrorDetail error(int rowIndex, String column, Object value, String message) {
        return ValidationErrorDetail.builder()
                .rowIndex(rowIndex).column(column).value(value).message(message).build();
    }

    private List<PreviewRow> buildPreview(List<ImportSessionRow> rows,
                                          List<ValidationErrorDetail> allErrors) {
        List<PreviewRow> preview = new ArrayList<>();
        rows.stream().limit(MAX_PREVIEW_ROWS).forEach(r -> {
            List<ValidationErrorDetail> rowErrors = allErrors.stream()
                    .filter(e -> e.getRowIndex() == r.getRowIndex())
                    .toList();
            preview.add(PreviewRow.builder()
                    .rowIndex(r.getRowIndex())
                    .data(fromJson(r.getRowData()))
                    .isValid(r.isValid())
                    .errors(rowErrors)
                    .build());
        });
        return preview;
    }

    // =====================
    // FILE PARSER
    // =====================

    private List<Map<String, Object>> parseFile(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null) throw new RuntimeException("File tidak valid");
        if (filename.endsWith(".csv"))  return parseCsv(file);
        if (filename.endsWith(".xlsx") || filename.endsWith(".xls")) return parseExcel(file);
        throw new RuntimeException("Format file tidak didukung, gunakan .csv atau .xlsx");
    }

    private List<Map<String, Object>> parseCsv(MultipartFile file) {
        try {
            List<Map<String, Object>> rows = new ArrayList<>();
            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
            String[] headers = reader.readLine().split(",");
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    row.put(headers[i].trim(), i < values.length ? values[i].trim() : null);
                }
                rows.add(row);
            }
            return rows;
        } catch (Exception e) {
            throw new RuntimeException("Gagal membaca file CSV: " + e.getMessage());
        }
    }

    private List<Map<String, Object>> parseExcel(MultipartFile file) {
        try {
            List<Map<String, Object>> rows = new ArrayList<>();
            Workbook workbook = WorkbookFactory.create(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) headers.add(cell.getStringCellValue().trim());

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                Map<String, Object> rowMap = new LinkedHashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j);
                    rowMap.put(headers.get(j), cell != null ? getCellValue(cell) : null);
                }
                rows.add(rowMap);
            }
            workbook.close();
            return rows;
        } catch (Exception e) {
            throw new RuntimeException("Gagal membaca file Excel: " + e.getMessage());
        }
    }

    private Object getCellValue(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getLocalDateTimeCellValue().toLocalDate().toString()
                    : cell.getNumericCellValue();
            case BOOLEAN -> cell.getBooleanCellValue();
            default      -> null;
        };
    }

    // =====================
    // JSON HELPERS
    // =====================

    private String toJson(Object obj) {
        try { return objectMapper.writeValueAsString(obj); }
        catch (Exception e) { throw new RuntimeException("Gagal serialize JSON"); }
    }

    private Map<String, Object> fromJson(String json) {
        try { return objectMapper.readValue(json, new TypeReference<>() {}); }
        catch (Exception e) { throw new RuntimeException("Gagal deserialize JSON"); }
    }
}