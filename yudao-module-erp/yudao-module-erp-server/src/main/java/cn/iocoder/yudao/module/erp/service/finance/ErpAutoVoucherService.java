package cn.iocoder.yudao.module.erp.service.finance;

import java.math.BigDecimal;

/**
 * ERP 凭证自动化 Service 接口
 *
 * 业务单据审核通过后，根据凭证模板自动生成记账凭证
 */
public interface ErpAutoVoucherService {

    /**
     * 业务单据审核通过后，自动创建记账凭证
     *
     * @param bizType   业务类型（如 purchase_in, sale_out, finance_receipt, finance_payment）
     * @param bizNo     业务单号
     * @param bizId     业务单据编号
     * @param amount    金额
     * @param summary   摘要
     */
    void createAutoVoucher(String bizType, String bizNo, Long bizId, BigDecimal amount, String summary);

}
