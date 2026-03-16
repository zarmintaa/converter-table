package converter.table.dto.response;

import converter.table.enums.TableType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TableConfigResponse {
    private String code;
    private String schemaCode;
    private String schemaName;
    private TableType type;
    private String tableName;
    private String label;
    private Boolean isActive;
    private List<ColumnConfigResponse> columns;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
