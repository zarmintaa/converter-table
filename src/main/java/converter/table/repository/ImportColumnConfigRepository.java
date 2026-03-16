package converter.table.repository;

import converter.table.entity.ImportColumnConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImportColumnConfigRepository extends JpaRepository<ImportColumnConfig, String> {

    List<ImportColumnConfig> findAllByTableConfigCodeOrderByDisplayOrderAsc(String tableCode);

    void deleteAllByTableConfigCode(String tableCode);

    List<ImportColumnConfig> findByTableConfig_Code(String tableCode);
}