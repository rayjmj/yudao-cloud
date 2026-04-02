package cn.iocoder.yudao.module.erp.service.quality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityTemplatePageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityTemplateSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityTemplateDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityTemplateItemDO;
import jakarta.validation.Valid;

import java.util.List;

public interface ErpQualityTemplateService {

    Long createTemplate(@Valid ErpQualityTemplateSaveReqVO createReqVO);

    void updateTemplate(@Valid ErpQualityTemplateSaveReqVO updateReqVO);

    void deleteTemplate(Long id);

    ErpQualityTemplateDO getTemplate(Long id);

    PageResult<ErpQualityTemplateDO> getTemplatePage(ErpQualityTemplatePageReqVO pageReqVO);

    List<ErpQualityTemplateItemDO> getTemplateItemsByTemplateId(Long templateId);

}
