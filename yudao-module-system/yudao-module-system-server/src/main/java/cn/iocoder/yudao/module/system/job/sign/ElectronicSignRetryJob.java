package cn.iocoder.yudao.module.system.job.sign;

import cn.iocoder.yudao.module.system.service.sign.ElectronicSignRetryService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

@Component
@Slf4j
public class ElectronicSignRetryJob {

    @Resource
    private ElectronicSignRetryService retryService;

    @XxlJob("electronicSignRetryJob")
    public void execute() {
        log.info("[execute][开始处理电子签署重试]");
        retryService.processPendingRetries();
        log.info("[execute][电子签署重试处理完成]");
    }

}
