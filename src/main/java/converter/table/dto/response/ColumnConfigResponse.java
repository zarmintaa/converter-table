package converter.table.dto.response;

import converter.table.enums.ColumnDataType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ColumnConfigResponse {
    private String code;
    private String columnName;
    private String label;
    private ColumnDataType dataType;
    private Boolean isRequired;
    private Integer maxLength;
    private Boolean isUnique;
    private String dateFormat;
    private Integer displayOrder;
}
