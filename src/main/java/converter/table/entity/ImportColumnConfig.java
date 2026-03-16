package converter.table.entity;

import converter.table.entity.base.BaseEntity;
import converter.table.enums.ColumnDataType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "import_column_config", schema = "dbo")
public class ImportColumnConfig extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_code", nullable = false)
    private ImportTableConfig tableConfig;

    @Column(name = "column_name", nullable = false)
    private String columnName;

    private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false)
    private ColumnDataType dataType;

    @Column(name = "is_required")
    private Boolean isRequired = false;

    @Column(name = "max_length")
    private Integer maxLength;

    @Column(name = "is_unique")
    private Boolean isUnique = false;

    @Column(name = "date_format")
    private String dateFormat;

    @Column(name = "display_order")
    private Integer displayOrder;
}