package converter.table.service;

import converter.table.dto.request.SchemaConfigRequest;
import converter.table.dto.response.SchemaConfigResponse;

import java.util.List;

public interface ImportSchemaConfigService {

    List<SchemaConfigResponse> findAll();

    SchemaConfigResponse findByCode(String code);

    SchemaConfigResponse create(SchemaConfigRequest request);

    SchemaConfigResponse update(String code, SchemaConfigRequest request);

    void delete(String code);
}
