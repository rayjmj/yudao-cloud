package cn.iocoder.yudao.module.erp.service.quality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityInspectionPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityInspectionSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityInspectionDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityInspectionItemDO;
import jakarta.validation.Valid;

import java.util.List;

public interface ErpQualityInspectionService {

    Long createInspection(@Valid ErpQualityInspectionSaveReqVO createReqVO);

    void updateInspection(@Valid ErpQualityInspectionSaveReqVO updateReqVO);

    void deleteInspection(Long id);

    ErpQualityInspectionDO getInspection(Long id);

    PageResult<ErpQualityInspectionDO> getInspectionPage(ErpQualityInspectionPageReqVO pageReqVO);

    List<ErpQualityInspectionItemDO> getInspectionItemsByInspectionId(Long inspectionId);

    void updateInspectionResult(Long id, Integer result);

}
