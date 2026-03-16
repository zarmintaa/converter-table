package converter.table.service;

import converter.table.dto.response.ExecuteImportResponse;
import converter.table.dto.response.UploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ImportDataService {

    UploadResponse uploadFile(String tableCode, MultipartFile file);

    UploadResponse uploadJson(String tableCode, List<Map<String, Object>> rows);

    ExecuteImportResponse execute(String sessionId);

    void cancel(String sessionId);

    void cleanExpiredSessions();
}
