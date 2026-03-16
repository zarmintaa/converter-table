package converter.table.controller;

import converter.table.dto.request.SchemaConfigRequest;
import converter.table.dto.response.ApiResponse;
import converter.table.dto.response.SchemaConfigResponse;
import converter.table.service.ImportSchemaConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/config/schema")
@RequiredArgsConstructor
public class ImportSchemaConfigController {

    private final ImportSchemaConfigService schemaService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SchemaConfigResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok("Berhasil", schemaService.findAll()));
    }

    @GetMapping("/{code}")
    public ResponseEntity<ApiResponse<SchemaConfigResponse>> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok("Berhasil", schemaService.findByCode(code)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SchemaConfigResponse>> create(@Valid @RequestBody SchemaConfigRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Schema berhasil dibuat", schemaService.create(request)));
    }

    @PutMapping("/{code}")
    public ResponseEntity<ApiResponse<SchemaConfigResponse>> update(
            @PathVariable String code,
            @Valid @RequestBody SchemaConfigRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Schema berhasil diupdate", schemaService.update(code, request)));
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String code) {
        schemaService.delete(code);
        return ResponseEntity.ok(ApiResponse.ok("Schema berhasil dihapus", null));
    }
}