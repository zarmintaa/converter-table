package converter.table.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SchemaConfigRequest {

    @NotBlank(message = "Schema name wajib diisi")
    @Size(max = 50, message = "Schema name maksimal 50 karakter")
    private String schemaName;

    @Size(max = 100, message = "Label maksimal 100 karakter")
    private String label;
}