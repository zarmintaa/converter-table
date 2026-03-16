package converter.table.repository;

import converter.table.entity.ImportSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ImportSessionRepository extends JpaRepository<ImportSession, String> {
    @Query("SELECT s FROM ImportSession s WHERE s.expiredAt < :now AND s.status = 'PENDING'")
    List<ImportSession> findExpiredSessions(LocalDateTime now);

    @Modifying
    @Query("DELETE FROM ImportSession s WHERE s.expiredAt < :now AND s.status = 'PENDING'")
    int deleteExpiredSessions(LocalDateTime now);

}
