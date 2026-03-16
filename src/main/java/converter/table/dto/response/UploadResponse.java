package converter.table.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UploadResponse {
    private String sessionId;
    private String tableCode;
    private String tableName;
    private int totalRows;
    private int validRows;
    private int invalidRows;
    private boolean isValid;
    private List<PreviewRow> preview;     // max 10 baris pertama
    private List<ValidationErrorDetail> errors;
    private String expiredAt;
}
