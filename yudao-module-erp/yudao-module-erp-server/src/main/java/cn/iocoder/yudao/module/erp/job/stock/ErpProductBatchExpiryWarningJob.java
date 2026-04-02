package cn.iocoder.yudao.module.erp.job.stock;

import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpProductBatchDO;
import cn.iocoder.yudao.module.erp.service.stock.ErpProductBatchService;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 产品批次近效期预警定时任务
 *
 * 扫描即将过期的批次，发送站内通知给仓库管理员
 */
@Component
@Slf4j
public class ErpProductBatchExpiryWarningJob {

    @Resource
    private ErpProductBatchService productBatchService;
    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    /**
     * 预警天数：30天内到期
     */
    private static final Integer WARNING_DAYS = 30;

    @XxlJob("productBatchExpiryWarningJob")
    public void execute() {
        LocalDate warningDate = LocalDate.now().plusDays(WARNING_DAYS);
        List<ErpProductBatchDO> expiringBatches = productBatchService.getExpiringBatchList(warningDate);

        if (expiringBatches.isEmpty()) {
            log.info("[execute][无近效期批次]");
            return;
        }

        for (ErpProductBatchDO batch : expiringBatches) {
            long daysToExpiry = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), batch.getExpiryDate());

            Map<String, Object> templateParams = new HashMap<>();
            templateParams.put("batchNo", batch.getBatchNo());
            templateParams.put("productName", batch.getProductId().toString());
            templateParams.put("expiryDate", batch.getExpiryDate().toString());
            templateParams.put("remainCount", batch.getRemainCount().toString());
            templateParams.put("daysToExpiry", String.valueOf(daysToExpiry));

            NotifySendSingleToUserReqDTO reqDTO = new NotifySendSingleToUserReqDTO();
            reqDTO.setUserId(1L); // TODO: 改为仓库管理员角色
            reqDTO.setTemplateCode("batch_expiry_warning");
            reqDTO.setTemplateParams(templateParams);

            try {
                notifyMessageSendApi.sendSingleMessageToAdmin(reqDTO);
            } catch (Exception e) {
                log.error("[execute][批次({})预警通知发送失败]", batch.getBatchNo(), e);
            }
        }

        log.info("[execute][批次近效期预警完成，预警数量: {}]", expiringBatches.size());
    }

}
