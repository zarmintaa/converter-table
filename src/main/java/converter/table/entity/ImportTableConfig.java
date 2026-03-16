package converter.table.entity;

import converter.table.entity.base.BaseEntity;
import converter.table.enums.TableType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "import_table_config", schema = "dbo")
public class ImportTableConfig extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schema_code", nullable = false)
    private ImportSchemaConfig schema;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableType type;

    @Column(name = "table_name", nullable = false)
    private String tableName;

    private String label;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "tableConfig", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ImportColumnConfig> columns;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schema_code", referencedColumnName = "code", insertable = false, updatable = false)
    private ImportSchemaConfig schemaConfig;
}

