package converter.table.service;

import converter.table.dto.request.TableConfigRequest;
import converter.table.dto.response.TableConfigResponse;

import java.util.List;

public interface ImportTableConfigService {

    List<TableConfigResponse> findAllBySchema(String schemaCode);

    TableConfigResponse findByCode(String code);

    TableConfigResponse create(TableConfigRequest request);

    TableConfigResponse update(String code, TableConfigRequest request);

    void delete(String code);
}
