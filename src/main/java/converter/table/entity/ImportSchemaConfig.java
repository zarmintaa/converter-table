package converter.table.entity;

import converter.table.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "import_schema_config", schema = "dbo")
public class ImportSchemaConfig extends BaseEntity {

    @Column(name = "schema_name", nullable = false, unique = true)
    private String schemaName;

    private String label;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "schema", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ImportTableConfig> tables;
}