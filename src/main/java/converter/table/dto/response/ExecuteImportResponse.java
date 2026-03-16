package converter.table.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExecuteImportResponse {
    private String sessionId;
    private String tableCode;
    private String tableName;
    private String schemaName;
    private int totalInserted;
}
