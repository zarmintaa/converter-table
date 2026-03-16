package converter.table.controller;

import converter.table.dto.request.TableConfigRequest;
import converter.table.dto.response.ApiResponse;
import converter.table.dto.response.TableConfigResponse;
import converter.table.service.ImportTableConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/config/table")
@RequiredArgsConstructor
public class ImportTableConfigController {

    private final ImportTableConfigService tableService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TableConfigResponse>>> findAllBySchema(
            @RequestParam String schemaCode) {
        return ResponseEntity.ok(ApiResponse.ok("Berhasil", tableService.findAllBySchema(schemaCode)));
    }

    @GetMapping("/{code}")
    public ResponseEntity<ApiResponse<TableConfigResponse>> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok("Berhasil", tableService.findByCode(code)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TableConfigResponse>> create(@Valid @RequestBody TableConfigRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Table config berhasil dibuat", tableService.create(request)));
    }

    @PutMapping("/{code}")
    public ResponseEntity<ApiResponse<TableConfigResponse>> update(
            @PathVariable String code,
            @Valid @RequestBody TableConfigRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Table config berhasil diupdate", tableService.update(code, request)));
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String code) {
        tableService.delete(code);
        return ResponseEntity.ok(ApiResponse.ok("Table config berhasil dihapus", null));
    }
}