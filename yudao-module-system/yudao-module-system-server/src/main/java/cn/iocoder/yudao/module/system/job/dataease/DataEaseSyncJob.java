package cn.iocoder.yudao.module.system.job.dataease;

import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseSyncService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DataEaseSyncJob {

    @Resource
    private DataEaseSyncService dataEaseSyncService;

    @XxlJob("dataEaseFullSyncJob")
    @TenantJob
    public void fullSync() {
        log.info("[DataEaseSyncJob] start full sync");
        dataEaseSyncService.fullSync();
        log.info("[DataEaseSyncJob] finish full sync");
    }

    @XxlJob("dataEaseIncrementSyncJob")
    @TenantJob
    public void incrementSync() {
        log.info("[DataEaseSyncJob] start increment sync");
        dataEaseSyncService.incrementalSync();
        log.info("[DataEaseSyncJob] finish increment sync");
    }
}
