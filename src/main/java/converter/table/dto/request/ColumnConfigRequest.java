package converter.table.dto.request;

import converter.table.enums.ColumnDataType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ColumnConfigRequest {

    @NotBlank(message = "Column name wajib diisi")
    @Size(max = 100, message = "Column name maksimal 100 karakter")
    private String columnName;

    @Size(max = 100, message = "Label maksimal 100 karakter")
    private String label;

    @NotNull(message = "Data type wajib diisi")
    private ColumnDataType dataType;

    private Boolean isRequired = false;

    private Integer maxLength;

    private Boolean isUnique = false;

    // Wajib diisi jika dataType = DATE
    private String dateFormat;

    private Integer displayOrder;
}