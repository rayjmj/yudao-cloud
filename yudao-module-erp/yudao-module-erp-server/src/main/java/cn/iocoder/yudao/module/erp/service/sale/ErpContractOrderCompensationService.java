package cn.iocoder.yudao.module.erp.service.sale;

import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpContractOrderCompensationDO;

/**
 * 合同创建订单补偿 Service 接口
 */
public interface ErpContractOrderCompensationService {

    /**
     * 创建补偿记录
     */
    Long createCompensation(Long contractId, String contractNo, String errorMsg);

    /**
     * 处理待补偿记录（定时任务调用）
     */
    void processPendingCompensations();

    /**
     * 标记补偿成功
     */
    void markSuccess(Long id, Long orderId);

    /**
     * 标记补偿失败
     */
    void markFailed(Long id, String errorMsg);

}
