package converter.table.dto.request;

import converter.table.enums.TableType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TableConfigRequest {

    @NotBlank(message = "Schema code wajib diisi")
    private String schemaCode;

    @NotNull(message = "Type wajib diisi")
    private TableType type;

    @NotBlank(message = "Table name wajib diisi")
    @Size(max = 100, message = "Table name maksimal 100 karakter")
    private String tableName;

    @Size(max = 100, message = "Label maksimal 100 karakter")
    private String label;

    @NotEmpty(message = "Kolom wajib diisi minimal 1")
    private List<ColumnConfigRequest> columns;
}