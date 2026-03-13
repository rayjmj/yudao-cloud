package cn.iocoder.yudao.module.system.job.im;

import cn.iocoder.yudao.module.system.service.im.ImCallService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * IM 来电超时定时任务
 *
 * <p>RINGING 超过 30 秒未接听 → MISSED，reject_reason=timeout，发送 call_rejected 到 RC</p>
 *
 * @author yudao
 */
@Component
@Slf4j
public class ImCallTimeoutJob {

    private static final int TIMEOUT_SECONDS = 30;

    @Resource
    private ImCallService imCallService;

    @Scheduled(cron = "0/10 * * * * ?")
    public void execute() {
        try {
            int count = imCallService.processCallTimeout(TIMEOUT_SECONDS);
            if (count > 0) {
                log.info("[ImCallTimeoutJob] 处理 {} 条超时来电", count);
            }
        } catch (Exception e) {
            log.error("[ImCallTimeoutJob] 执行失败", e);
        }
    }
}
