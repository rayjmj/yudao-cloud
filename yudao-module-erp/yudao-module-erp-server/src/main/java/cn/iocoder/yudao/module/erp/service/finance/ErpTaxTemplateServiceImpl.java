package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpTaxTemplateDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpTaxTemplateMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.TAX_TEMPLATE_NOT_EXISTS;

/**
 * ERP 税率模板 Service 实现
 */
@Service
@Validated
public class ErpTaxTemplateServiceImpl implements ErpTaxTemplateService {

    @Resource
    private ErpTaxTemplateMapper taxTemplateMapper;

    @Override
    public Long createTaxTemplate(ErpTaxTemplateDO createReq) {
        taxTemplateMapper.insert(createReq);
        return createReq.getId();
    }

    @Override
    public void updateTaxTemplate(ErpTaxTemplateDO updateReq) {
        validateExists(updateReq.getId());
        taxTemplateMapper.updateById(updateReq);
    }

    @Override
    public void deleteTaxTemplate(Long id) {
        validateExists(id);
        taxTemplateMapper.deleteById(id);
    }

    @Override
    public ErpTaxTemplateDO getTaxTemplate(Long id) {
        return taxTemplateMapper.selectById(id);
    }

    @Override
    public List<ErpTaxTemplateDO> getSimpleList() {
        return taxTemplateMapper.selectSimpleList();
    }

    private void validateExists(Long id) {
        if (id == null || taxTemplateMapper.selectById(id) == null) {
            throw exception(TAX_TEMPLATE_NOT_EXISTS);
        }
    }

}
