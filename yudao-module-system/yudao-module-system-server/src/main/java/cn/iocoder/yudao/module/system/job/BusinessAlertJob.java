package cn.iocoder.yudao.module.system.job;

import cn.iocoder.yudao.module.system.service.notify.BusinessAlertService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 业务预警定时任务
 *
 * <p>每天早上8:00执行5项预警检查：合同到期、批次近效期、证照到期、库存不足、回款逾期</p>
 * <p>管理入口：基础设施 → 定时任务（handler_name = businessAlertJob）</p>
 */
@Component
@Slf4j
public class BusinessAlertJob {

    private static final String HANDLER_NAME = "businessAlertJob";
    /** 提前预警天数 */
    private static final int ALERT_DAYS = 30;

    @Resource
    private BusinessAlertService businessAlertService;
    @Resource
    private DataSource dataSource;
    @Resource(name = "systemInfraJobStatusChecker")
    private InfraJobStatusChecker jobStatusChecker;

    /**
     * 每天早上8:00执行预警检查
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void execute() {
        if (!jobStatusChecker.shouldExecute(HANDLER_NAME)) {
            return;
        }
        log.info("[execute] 开始业务预警检查");

        int totalAlerts = 0;
        totalAlerts += checkContractExpiry();
        totalAlerts += checkBatchExpiry();
        totalAlerts += checkCertificateExpiry();
        totalAlerts += checkStockLow();
        totalAlerts += checkReceivableOverdue();

        log.info("[execute] 预警检查完成, 共发送 {} 条预警", totalAlerts);
    }

    /**
     * 检查合同到期（crm_contract 表，end_time 在未来 ALERT_DAYS 天内且审批通过）
     */
    private int checkContractExpiry() {
        String sql = "SELECT id, `no`, DATEDIFF(end_time, NOW()) AS days_left " +
                "FROM crm_contract " +
                "WHERE deleted = 0 AND audit_status = 20 " +
                "AND end_time >= NOW() AND end_time <= DATE_ADD(NOW(), INTERVAL ? DAY)";
        int count = 0;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ALERT_DAYS);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long contractId = rs.getLong("id");
                    String contractNo = rs.getString("no");
                    int daysLeft = rs.getInt("days_left");
                    businessAlertService.sendContractExpiryAlert(contractId, contractNo, daysLeft);
                    count++;
                }
            }
        } catch (Exception e) {
            log.error("[checkContractExpiry] 查询合同到期预警失败", e);
        }
        log.info("[checkContractExpiry] 发送合同到期预警 {} 条", count);
        return count;
    }

    /**
     * 检查批次近效期（erp_product_batch 表，expiry_date 在未来 ALERT_DAYS 天内且仍有库存）
     */
    private int checkBatchExpiry() {
        String sql = "SELECT b.id, b.batch_no, b.expiry_date, DATEDIFF(b.expiry_date, CURDATE()) AS days_left, " +
                "p.name AS product_name " +
                "FROM erp_product_batch b " +
                "LEFT JOIN erp_product p ON b.product_id = p.id " +
                "WHERE b.deleted = 0 AND b.status = 0 AND b.remain_count > 0 " +
                "AND b.expiry_date >= CURDATE() AND b.expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY)";
        int count = 0;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ALERT_DAYS);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long batchId = rs.getLong("id");
                    String batchNo = rs.getString("batch_no");
                    String productName = rs.getString("product_name");
                    int daysLeft = rs.getInt("days_left");
                    businessAlertService.sendBatchExpiryAlert(batchId, batchNo,
                            productName != null ? productName : "未知产品", daysLeft);
                    count++;
                }
            }
        } catch (Exception e) {
            log.error("[checkBatchExpiry] 查询批次近效期预警失败", e);
        }
        log.info("[checkBatchExpiry] 发送批次近效期预警 {} 条", count);
        return count;
    }

    /**
     * 检查证照到期（oa_certificate 表，expiry_date 在未来 ALERT_DAYS 天内且状态正常）
     */
    private int checkCertificateExpiry() {
        String sql = "SELECT id, certificate_name, DATEDIFF(expiry_date, CURDATE()) AS days_left " +
                "FROM oa_certificate " +
                "WHERE deleted = 0 AND status = 0 " +
                "AND expiry_date >= CURDATE() AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY)";
        int count = 0;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ALERT_DAYS);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long certId = rs.getLong("id");
                    String certName = rs.getString("certificate_name");
                    int daysLeft = rs.getInt("days_left");
                    businessAlertService.sendCertificateExpiryAlert(certId, certName, daysLeft);
                    count++;
                }
            }
        } catch (Exception e) {
            log.error("[checkCertificateExpiry] 查询证照到期预警失败", e);
        }
        log.info("[checkCertificateExpiry] 发送证照到期预警 {} 条", count);
        return count;
    }

    /**
     * 检查库存不足（erp_stock 表汇总库存 < 产品安全库存）
     * 安全库存取 erp_product.min_price 字段（复用为安全库存阈值，或可新增字段）
     */
    private int checkStockLow() {
        String sql = "SELECT p.id AS product_id, p.name AS product_name, " +
                "IFNULL(SUM(s.count), 0) AS current_stock, " +
                "IFNULL(p.min_price, 0) AS min_stock " +
                "FROM erp_product p " +
                "LEFT JOIN erp_stock s ON p.id = s.product_id AND s.deleted = 0 " +
                "WHERE p.deleted = 0 AND p.status = 0 " +
                "GROUP BY p.id, p.name, p.min_price " +
                "HAVING current_stock < min_stock AND min_stock > 0";
        int count = 0;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Long productId = rs.getLong("product_id");
                String productName = rs.getString("product_name");
                int currentStock = rs.getInt("current_stock");
                int minStock = rs.getInt("min_stock");
                businessAlertService.sendStockLowAlert(productId, productName, currentStock, minStock);
                count++;
            }
        } catch (Exception e) {
            log.error("[checkStockLow] 查询库存不足预警失败", e);
        }
        log.info("[checkStockLow] 发送库存不足预警 {} 条", count);
        return count;
    }

    /**
     * 检查回款逾期（crm_receivable_plan 表，计划回款日已过期且未关联回款记录）
     */
    private int checkReceivableOverdue() {
        String sql = "SELECT rp.id, rp.customer_id, DATEDIFF(NOW(), rp.return_time) AS overdue_days, " +
                "c.name AS customer_name " +
                "FROM crm_receivable_plan rp " +
                "LEFT JOIN crm_customer c ON rp.customer_id = c.id " +
                "WHERE rp.deleted = 0 AND rp.receivable_id IS NULL " +
                "AND rp.return_time < NOW()";
        int count = 0;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Long receivableId = rs.getLong("id");
                String customerName = rs.getString("customer_name");
                int overdueDays = rs.getInt("overdue_days");
                businessAlertService.sendReceivableOverdueAlert(receivableId,
                        customerName != null ? customerName : "未知客户", overdueDays);
                count++;
            }
        } catch (Exception e) {
            log.error("[checkReceivableOverdue] 查询回款逾期预警失败", e);
        }
        log.info("[checkReceivableOverdue] 发送回款逾期预警 {} 条", count);
        return count;
    }
}
