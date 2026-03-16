package converter.table.controller;


import converter.table.dto.response.*;
import converter.table.service.ImportDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/import")
@RequiredArgsConstructor
public class ImportDataController {

    private final ImportDataService importDataService;

    @PostMapping(value = "/upload/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadResponse>> uploadFile(
            @RequestParam String tableCode,
            @RequestParam MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok("Upload berhasil",
                importDataService.uploadFile(tableCode, file)));
    }

    @PostMapping("/upload/json")
    public ResponseEntity<ApiResponse<UploadResponse>> uploadJson(
            @RequestParam String tableCode,
            @RequestBody List<Map<String, Object>> rows) {
        return ResponseEntity.ok(ApiResponse.ok("Upload berhasil",
                importDataService.uploadJson(tableCode, rows)));
    }

    @PostMapping("/execute/{sessionId}")
    public ResponseEntity<ApiResponse<ExecuteImportResponse>> execute(
            @PathVariable String sessionId) {
        return ResponseEntity.ok(ApiResponse.ok("Import berhasil",
                importDataService.execute(sessionId)));
    }

    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable String sessionId) {
        importDataService.cancel(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Session dibatalkan", null));
    }
}