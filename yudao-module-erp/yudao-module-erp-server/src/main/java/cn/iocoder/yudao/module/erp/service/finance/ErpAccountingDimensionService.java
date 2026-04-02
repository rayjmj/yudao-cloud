package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountingDimensionDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountingDimensionValueDO;

import java.util.List;

/**
 * ERP 会计维度 Service 接口
 */
public interface ErpAccountingDimensionService {

    Long createDimension(ErpAccountingDimensionDO createReq);

    void updateDimension(ErpAccountingDimensionDO updateReq);

    void deleteDimension(Long id);

    ErpAccountingDimensionDO getDimension(Long id);

    List<ErpAccountingDimensionDO> getSimpleList();

    Long createDimensionValue(ErpAccountingDimensionValueDO createReq);

    void updateDimensionValue(ErpAccountingDimensionValueDO updateReq);

    void deleteDimensionValue(Long id);

    List<ErpAccountingDimensionValueDO> getDimensionValueList(Long dimensionId);

}
