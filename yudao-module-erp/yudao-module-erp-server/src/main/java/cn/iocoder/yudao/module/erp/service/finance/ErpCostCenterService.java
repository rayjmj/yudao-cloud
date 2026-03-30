package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpCostCenterDO;

import java.util.List;

/**
 * ERP 成本中心 Service 接口
 */
public interface ErpCostCenterService {

    Long createCostCenter(ErpCostCenterDO costCenter);

    void updateCostCenter(ErpCostCenterDO costCenter);

    void deleteCostCenter(Long id);

    ErpCostCenterDO getCostCenter(Long id);

    List<ErpCostCenterDO> getCostCenterList(Integer status);

    List<ErpCostCenterDO> getCostCenterSimpleList();

}
