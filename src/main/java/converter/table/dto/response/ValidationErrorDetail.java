package converter.table.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ValidationErrorDetail {
    private int rowIndex;
    private String column;
    private Object value;
    private String message;
}