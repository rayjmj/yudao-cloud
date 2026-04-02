package cn.iocoder.yudao.module.system.service.notify;

public interface BusinessAlertService {

    void sendContractExpiryAlert(Long contractId, String contractNo, Integer daysLeft);

    void sendReceivableOverdueAlert(Long receivableId, String customerName, Integer overdueDays);

    void sendStockLowAlert(Long productId, String productName, Integer currentStock, Integer minStock);

    void sendBatchExpiryAlert(Long batchId, String batchNo, String productName, Integer daysLeft);

    void sendCertificateExpiryAlert(Long certId, String certName, Integer daysLeft);

    void sendBudgetExceedAlert(String budgetName, String amount, String budgetAmount);
}
