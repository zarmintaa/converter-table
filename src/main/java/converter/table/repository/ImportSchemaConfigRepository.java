package converter.table.repository;

import converter.table.entity.ImportSchemaConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImportSchemaConfigRepository extends JpaRepository<ImportSchemaConfig, String> {

    Optional<ImportSchemaConfig> findBySchemaNameAndIsActiveTrue(String schemaName);

    List<ImportSchemaConfig> findAllByIsActiveTrue();

    boolean existsBySchemaName(String schemaName);
}
