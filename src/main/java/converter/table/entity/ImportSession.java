package converter.table.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "import_session", schema = "dbo")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportSession {

    @Id
    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "table_code", nullable = false)
    private String tableCode;

    @Column(name = "status", nullable = false)
    private String status; // PENDING, EXECUTED, CANCELLED

    @Column(name = "total_rows")
    private int totalRows;

    @Column(name = "valid_rows")
    private int validRows;

    @Column(name = "invalid_rows")
    private int invalidRows;

    @Column(name = "is_valid")
    private boolean isValid;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;
}