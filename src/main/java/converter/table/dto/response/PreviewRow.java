package converter.table.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class PreviewRow {
    private int rowIndex;
    private Map<String, Object> data;
    private boolean isValid;
    private List<ValidationErrorDetail> errors;
}
