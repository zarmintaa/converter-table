package converter.table.repository;

import converter.table.entity.ImportTableConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface ImportTableConfigRepository extends JpaRepository<ImportTableConfig, String> {

    List<ImportTableConfig> findAllBySchemaCodeAndIsActiveTrue(String schemaCode);

    Optional<ImportTableConfig> findByCodeAndIsActiveTrue(String code);

    boolean existsBySchemaCodeAndTableName(String schemaCode, String tableName);

    Optional<Object> findByCode(String tableCode);
}