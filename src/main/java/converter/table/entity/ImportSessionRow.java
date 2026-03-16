package converter.table.entity;



import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "import_session_row", schema = "dbo")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportSessionRow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @Column(name = "row_index", nullable = false)
    private int rowIndex;

    @Column(name = "row_data", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String rowData; // JSON string

    @Column(name = "is_valid")
    private boolean isValid;

    @Column(name = "error_detail", columnDefinition = "NVARCHAR(MAX)")
    private String errorDetail; // JSON array string
}