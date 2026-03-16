package converter.table.service.impl;

import converter.table.dto.request.ColumnConfigRequest;
import converter.table.dto.request.TableConfigRequest;
import converter.table.dto.response.ColumnConfigResponse;
import converter.table.dto.response.TableConfigResponse;
import converter.table.entity.ImportColumnConfig;
import converter.table.entity.ImportSchemaConfig;
import converter.table.entity.ImportTableConfig;
import converter.table.repository.ImportColumnConfigRepository;
import converter.table.repository.ImportSchemaConfigRepository;
import converter.table.repository.ImportTableConfigRepository;
import converter.table.service.ImportTableConfigService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportTableConfigServiceImpl implements ImportTableConfigService {

    private final ImportTableConfigRepository tableRepository;
    private final ImportSchemaConfigRepository schemaRepository;
    private final ImportColumnConfigRepository columnRepository;

    private TableConfigResponse toResponse(ImportTableConfig table) {
        List<ColumnConfigResponse> columns = columnRepository
                .findAllByTableConfigCodeOrderByDisplayOrderAsc(table.getCode())
                .stream()
                .map(col -> ColumnConfigResponse.builder()
                        .code(col.getCode())
                        .columnName(col.getColumnName())
                        .label(col.getLabel())
                        .dataType(col.getDataType())
                        .isRequired(col.getIsRequired())
                        .maxLength(col.getMaxLength())
                        .isUnique(col.getIsUnique())
                        .dateFormat(col.getDateFormat())
                        .displayOrder(col.getDisplayOrder())
                        .build())
                .collect(Collectors.toList());

        return TableConfigResponse.builder()
                .code(table.getCode())
                .schemaCode(table.getSchema().getCode())
                .schemaName(table.getSchema().getSchemaName())
                .type(table.getType())
                .tableName(table.getTableName())
                .label(table.getLabel())
                .isActive(table.getIsActive())
                .columns(columns)
                .createdAt(table.getCreatedAt())
                .createdBy(table.getCreatedBy())
                .updatedAt(table.getUpdatedAt())
                .updatedBy(table.getUpdatedBy())
                .build();
    }

    @Override
    public List<TableConfigResponse> findAllBySchema(String schemaCode) {
         return tableRepository.findAllBySchemaCodeAndIsActiveTrue(schemaCode)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TableConfigResponse findByCode(String code) {
        ImportTableConfig table = tableRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> new EntityNotFoundException("Table config tidak ditemukan: " + code));
        return toResponse(table);
    }

    @Override
    @Transactional
    public TableConfigResponse create(TableConfigRequest request) {
        ImportSchemaConfig schema = schemaRepository.findById(request.getSchemaCode())
                .orElseThrow(() -> new EntityNotFoundException("Schema tidak ditemukan: " + request.getSchemaCode()));

        if (tableRepository.existsBySchemaCodeAndTableName(request.getSchemaCode(), request.getTableName())) {
            throw new IllegalArgumentException("Table sudah terdaftar di schema ini: " + request.getTableName());
        }

        ImportTableConfig table = new ImportTableConfig();
        table.setSchema(schema);
        table.setType(request.getType());
        table.setTableName(request.getTableName());
        table.setLabel(request.getLabel());
        table.setIsActive(true);

        ImportTableConfig saved = tableRepository.save(table);

        // Simpan kolom-kolomnya
        saveColumns(saved, request.getColumns());

        log.info("Table config created: {}", saved.getCode());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public TableConfigResponse update(String code, TableConfigRequest request) {
        ImportTableConfig table = tableRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> new EntityNotFoundException("Table config tidak ditemukan: " + code));

        // Cek duplikat jika table name berubah
        if (!table.getTableName().equals(request.getTableName())
                && tableRepository.existsBySchemaCodeAndTableName(request.getSchemaCode(), request.getTableName())) {
            throw new IllegalArgumentException("Table sudah terdaftar di schema ini: " + request.getTableName());
        }

        table.setTableName(request.getTableName());
        table.setLabel(request.getLabel());
        table.setType(request.getType());

        ImportTableConfig saved = tableRepository.save(table);

        // Hapus kolom lama, simpan kolom baru
        columnRepository.deleteAllByTableConfigCode(code);
        saveColumns(saved, request.getColumns());

        log.info("Table config updated: {}", saved.getCode());
        return toResponse(saved);

    }

    @Override
    @Transactional
    public void delete(String code) {
        ImportTableConfig table = tableRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> new EntityNotFoundException("Table config tidak ditemukan: " + code));
        table.setIsActive(false);
        tableRepository.save(table);
        log.info("Table config deactivated: {}", code);
    }

    private void saveColumns(ImportTableConfig table, List<ColumnConfigRequest> columnRequests) {
        List<ImportColumnConfig> columns = new ArrayList<>();
        for (int i = 0; i < columnRequests.size(); i++) {
            ColumnConfigRequest req = columnRequests.get(i);
            ImportColumnConfig col = new ImportColumnConfig();
            col.setTableConfig(table);
            col.setColumnName(req.getColumnName());
            col.setLabel(req.getLabel());
            col.setDataType(req.getDataType());
            col.setIsRequired(req.getIsRequired());
            col.setMaxLength(req.getMaxLength());
            col.setIsUnique(req.getIsUnique());
            col.setDateFormat(req.getDateFormat());
            col.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : i + 1);
            columns.add(col);
        }
        columnRepository.saveAll(columns);
    }
}
