package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpTaxTemplateDO;

import java.util.List;

/**
 * ERP 税率模板 Service 接口
 */
public interface ErpTaxTemplateService {

    Long createTaxTemplate(ErpTaxTemplateDO createReq);

    void updateTaxTemplate(ErpTaxTemplateDO updateReq);

    void deleteTaxTemplate(Long id);

    ErpTaxTemplateDO getTaxTemplate(Long id);

    List<ErpTaxTemplateDO> getSimpleList();

}
