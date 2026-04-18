package cn.iocoder.yudao.module.erp.service.quality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityTemplatePageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityTemplateSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityTemplateDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityTemplateItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.quality.ErpQualityTemplateItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.quality.ErpQualityTemplateMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.QUALITY_TEMPLATE_NOT_EXISTS;

@Service
@Validated
public class ErpQualityTemplateServiceImpl implements ErpQualityTemplateService {

    @Resource(name = "erpQualityTemplateMapper")
    private ErpQualityTemplateMapper templateMapper;

    @Resource
    private ErpQualityTemplateItemMapper templateItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTemplate(ErpQualityTemplateSaveReqVO createReqVO) {
        ErpQualityTemplateDO template = BeanUtils.toBean(createReqVO, ErpQualityTemplateDO.class);
        templateMapper.insert(template);
        // 保存检验项
        if (createReqVO.getItems() != null) {
            createReqVO.getItems().forEach(item -> {
                ErpQualityTemplateItemDO itemDO = BeanUtils.toBean(item, ErpQualityTemplateItemDO.class);
                itemDO.setTemplateId(template.getId());
                templateItemMapper.insert(itemDO);
            });
        }
        return template.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(ErpQualityTemplateSaveReqVO updateReqVO) {
        validateTemplateExists(updateReqVO.getId());
        ErpQualityTemplateDO updateObj = BeanUtils.toBean(updateReqVO, ErpQualityTemplateDO.class);
        templateMapper.updateById(updateObj);
        // 重建检验项
        templateItemMapper.deleteByTemplateId(updateReqVO.getId());
        if (updateReqVO.getItems() != null) {
            updateReqVO.getItems().forEach(item -> {
                ErpQualityTemplateItemDO itemDO = BeanUtils.toBean(item, ErpQualityTemplateItemDO.class);
                itemDO.setTemplateId(updateReqVO.getId());
                templateItemMapper.insert(itemDO);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        validateTemplateExists(id);
        templateMapper.deleteById(id);
        templateItemMapper.deleteByTemplateId(id);
    }

    @Override
    public ErpQualityTemplateDO getTemplate(Long id) {
        return templateMapper.selectById(id);
    }

    @Override
    public PageResult<ErpQualityTemplateDO> getTemplatePage(ErpQualityTemplatePageReqVO pageReqVO) {
        return templateMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ErpQualityTemplateItemDO> getTemplateItemsByTemplateId(Long templateId) {
        return templateItemMapper.selectListByTemplateId(templateId);
    }

    private void validateTemplateExists(Long id) {
        if (templateMapper.selectById(id) == null) {
            throw exception(QUALITY_TEMPLATE_NOT_EXISTS);
        }
    }

}
