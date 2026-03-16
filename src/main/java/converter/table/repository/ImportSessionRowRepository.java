package converter.table.repository;

import converter.table.entity.ImportSessionRow;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImportSessionRowRepository extends JpaRepository<ImportSessionRow, Long> {

    // Fetch per chunk pakai pagination
    @Query("SELECT r FROM ImportSessionRow r WHERE r.sessionId = :sessionId ORDER BY r.rowIndex")
    List<ImportSessionRow> findChunk(@Param("sessionId") String sessionId, Pageable pageable);

    List<ImportSessionRow> findBySessionIdOrderByRowIndex(String sessionId);

    @Modifying
    @Query("DELETE FROM ImportSessionRow r WHERE r.sessionId = :sessionId")
    void deleteBySessionId(String sessionId);

    @Modifying
    @Query("DELETE FROM ImportSessionRow r WHERE r.sessionId IN :sessionIds")
    void deleteBySessionIdIn(List<String> sessionIds);
}
