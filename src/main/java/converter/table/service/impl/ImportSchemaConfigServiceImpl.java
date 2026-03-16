package converter.table.service.impl;

import converter.table.dto.request.SchemaConfigRequest;
import converter.table.dto.response.SchemaConfigResponse;
import converter.table.entity.ImportSchemaConfig;
import converter.table.repository.ImportSchemaConfigRepository;
import converter.table.service.ImportSchemaConfigService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImportSchemaConfigServiceImpl implements ImportSchemaConfigService {

    private final ImportSchemaConfigRepository schemaRepository;

    private SchemaConfigResponse toResponse(ImportSchemaConfig schema) {
        return SchemaConfigResponse.builder()
                .code(schema.getCode())
                .schemaName(schema.getSchemaName())
                .label(schema.getLabel())
                .isActive(schema.getIsActive())
                .createdAt(schema.getCreatedAt())
                .createdBy(schema.getCreatedBy())
                .updatedAt(schema.getUpdatedAt())
                .updatedBy(schema.getUpdatedBy())
                .build();
    }

    @Override
    public List<SchemaConfigResponse> findAll() {
        return schemaRepository.findAllByIsActiveTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SchemaConfigResponse findByCode(String code) {
        ImportSchemaConfig schema = schemaRepository.findById(code)
                .orElseThrow(() -> new EntityNotFoundException("Schema tidak ditemukan: " + code));
        return toResponse(schema);
    }

    @Override
    @Transactional
    public SchemaConfigResponse create(SchemaConfigRequest request) {
        if (schemaRepository.existsBySchemaName(request.getSchemaName())) {
            throw new IllegalArgumentException("Schema name sudah terdaftar: " + request.getSchemaName());
        }

        ImportSchemaConfig schema = new ImportSchemaConfig();
        schema.setSchemaName(request.getSchemaName());
        schema.setLabel(request.getLabel());
        schema.setIsActive(true);

        ImportSchemaConfig saved = schemaRepository.save(schema);
        log.info("Schema config created: {}", saved.getCode());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public SchemaConfigResponse update(String code, SchemaConfigRequest request) {
        ImportSchemaConfig schema = schemaRepository.findById(code)
                .orElseThrow(() -> new EntityNotFoundException("Schema tidak ditemukan: " + code));

        // Cek duplikat nama jika nama berubah
        if (!schema.getSchemaName().equals(request.getSchemaName())
                && schemaRepository.existsBySchemaName(request.getSchemaName())) {
            throw new IllegalArgumentException("Schema name sudah terdaftar: " + request.getSchemaName());
        }

        schema.setSchemaName(request.getSchemaName());
        schema.setLabel(request.getLabel());

        ImportSchemaConfig saved = schemaRepository.save(schema);
        log.info("Schema config updated: {}", saved.getCode());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String code) {
        ImportSchemaConfig schema = schemaRepository.findById(code)
                .orElseThrow(() -> new EntityNotFoundException("Schema tidak ditemukan: " + code));
        schema.setIsActive(false);
        schemaRepository.save(schema);
        log.info("Schema config deactivated: {}", code);
    }


}
