package cn.iocoder.yudao.module.system.service.notify;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

/**
 * 业务预警服务
 */
@Service
@Validated
@Slf4j
public class BusinessAlertServiceImpl implements BusinessAlertService {

    @Resource
    private NotifySendService notifySendService;

    @Override
    public void sendContractExpiryAlert(Long contractId, String contractNo, Integer daysLeft) {
        try {
            notifySendService.sendSingleNotifyToAdmin(1L, "contract_expiry_alert",
                    Map.of("contractNo", contractNo, "daysLeft", String.valueOf(daysLeft)));
        } catch (Exception e) {
            log.error("[sendContractExpiryAlert] 发送合同到期预警失败, contractId={}", contractId, e);
        }
    }

    @Override
    public void sendReceivableOverdueAlert(Long receivableId, String customerName, Integer overdueDays) {
        try {
            notifySendService.sendSingleNotifyToAdmin(1L, "receivable_overdue_alert",
                    Map.of("customerName", customerName, "overdueDays", String.valueOf(overdueDays)));
        } catch (Exception e) {
            log.error("[sendReceivableOverdueAlert] 发送回款逾期预警失败, receivableId={}", receivableId, e);
        }
    }

    @Override
    public void sendStockLowAlert(Long productId, String productName, Integer currentStock, Integer minStock) {
        try {
            notifySendService.sendSingleNotifyToAdmin(1L, "stock_low_alert",
                    Map.of("productName", productName, "currentStock", String.valueOf(currentStock),
                            "minStock", String.valueOf(minStock)));
        } catch (Exception e) {
            log.error("[sendStockLowAlert] 发送库存不足预警失败, productId={}", productId, e);
        }
    }

    @Override
    public void sendBatchExpiryAlert(Long batchId, String batchNo, String productName, Integer daysLeft) {
        try {
            notifySendService.sendSingleNotifyToAdmin(1L, "batch_expiry_alert",
                    Map.of("batchNo", batchNo, "productName", productName, "daysLeft", String.valueOf(daysLeft)));
        } catch (Exception e) {
            log.error("[sendBatchExpiryAlert] 发送批次近效期预警失败, batchId={}", batchId, e);
        }
    }

    @Override
    public void sendCertificateExpiryAlert(Long certId, String certName, Integer daysLeft) {
        try {
            notifySendService.sendSingleNotifyToAdmin(1L, "certificate_expiry_alert",
                    Map.of("certName", certName, "daysLeft", String.valueOf(daysLeft)));
        } catch (Exception e) {
            log.error("[sendCertificateExpiryAlert] 发送证照到期预警失败, certId={}", certId, e);
        }
    }

    @Override
    public void sendBudgetExceedAlert(String budgetName, String amount, String budgetAmount) {
        try {
            notifySendService.sendSingleNotifyToAdmin(1L, "budget_exceed_alert",
                    Map.of("budgetName", budgetName, "amount", amount, "budgetAmount", budgetAmount));
        } catch (Exception e) {
            log.error("[sendBudgetExceedAlert] 发送预算超支预警失败, budgetName={}", budgetName, e);
        }
    }
}
