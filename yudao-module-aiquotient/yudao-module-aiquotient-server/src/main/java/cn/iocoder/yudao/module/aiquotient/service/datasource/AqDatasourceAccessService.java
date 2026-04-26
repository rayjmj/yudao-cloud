package cn.iocoder.yudao.module.aiquotient.service.datasource;

import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourceAccessRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourceAccessSaveReqVO;

import java.util.List;

public interface AqDatasourceAccessService {

    void saveAccess(AqDatasourceAccessSaveReqVO reqVO);

    AqDatasourceAccessRespVO getAccess(Long datasourceId);

    boolean canAccess(Long datasourceId, Long userId);

    List<Long> getAccessibleDatasourceIds(Long userId);

}
