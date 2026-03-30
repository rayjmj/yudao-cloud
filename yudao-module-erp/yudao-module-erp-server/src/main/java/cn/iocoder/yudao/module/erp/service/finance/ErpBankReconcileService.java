package cn.iocoder.yudao.module.erp.service.finance;

/**
 * ERP 银企对账 Service 接口
 */
public interface ErpBankReconcileService {

    /**
     * 对指定银行账户执行自动对账
     *
     * @param bankAccountId 银行账户编号
     * @return 成功匹配条数
     */
    int autoReconcile(Long bankAccountId);

    /**
     * 手动对账：将指定流水与业务单据匹配
     *
     * @param statementId 银行流水编号
     * @param voucherType 业务类型（payment / receipt）
     * @param voucherId 业务 ID
     */
    void manualReconcile(Long statementId, String voucherType, Long voucherId);

    /**
     * 取消对账
     */
    void cancelReconcile(Long statementId);

}
