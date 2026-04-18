package cn.iocoder.yudao.module.databi.job;

import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetCacheDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetCacheMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetMapper;
import cn.iocoder.yudao.module.databi.service.dataset.DatasetService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DataBI 数据集缓存刷新 Job
 * <p>
 * 定时查询启用缓存的数据集，对已过期的缓存重新执行查询并更新。
 * <p>
 * 由 XXL-Job 或其他调度框架调用 {@link #execute()} 方法。
 *
 * @author DataBI
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DatasetCacheRefreshJob {

    private final DatasetMapper datasetMapper;
    private final DatasetCacheMapper datasetCacheMapper;
    private final DatasetService datasetService;

    /**
     * 执行数据集缓存刷新
     */
    public void execute() {
        log.info("[DataBI][DatasetCacheRefreshJob] 开始执行数据集缓存刷新");

        try {
            // 1. 查询所有启用缓存的数据集
            List<DatasetDO> datasets = datasetMapper.selectList(new LambdaQueryWrapper<DatasetDO>()
                    .eq(DatasetDO::getCacheEnabled, true)
                    .isNotNull(DatasetDO::getCacheRefreshCron));

            if (datasets.isEmpty()) {
                log.info("[DataBI][DatasetCacheRefreshJob] 无启用缓存的数据集");
                return;
            }

            int refreshedCount = 0;
            int failedCount = 0;

            for (DatasetDO dataset : datasets) {
                try {
                    // 2. 检查是否有过期的缓存
                    DatasetCacheDO cache = datasetCacheMapper.selectOne(new LambdaQueryWrapper<DatasetCacheDO>()
                            .eq(DatasetCacheDO::getDatasetId, dataset.getId())
                            .orderByDesc(DatasetCacheDO::getId)
                            .last("LIMIT 1"));

                    boolean needRefresh = false;
                    if (cache == null) {
                        // 无缓存，需要刷新
                        needRefresh = true;
                    } else if (cache.getExpireTime() != null && LocalDateTime.now().isAfter(cache.getExpireTime())) {
                        // 缓存已过期
                        needRefresh = true;
                    }

                    if (!needRefresh) {
                        continue;
                    }

                    // 3. 重新执行查询获取数据
                    log.info("[DataBI][DatasetCacheRefreshJob] 刷新数据集缓存: datasetId={}, name={}",
                            dataset.getId(), dataset.getName());

                    List<Map<String, Object>> data = datasetService.previewData(dataset.getId(), null, 50000);

                    // 4. 更新缓存
                    DatasetCacheDO newCache = DatasetCacheDO.builder()
                            .datasetId(dataset.getId())
                            .cacheKey("auto_refresh_" + System.currentTimeMillis())
                            .resultData(data.toString()) // 简化实现，实际应使用 JSON 序列化
                            .rowCount(data.size())
                            .expireTime(calculateExpireTime(dataset.getCacheRefreshCron()))
                            .build();

                    if (cache != null) {
                        // 更新已有缓存
                        newCache.setId(cache.getId());
                        datasetCacheMapper.updateById(newCache);
                    } else {
                        // 新建缓存
                        datasetCacheMapper.insert(newCache);
                    }

                    refreshedCount++;
                } catch (Exception e) {
                    failedCount++;
                    log.error("[DataBI][DatasetCacheRefreshJob] 数据集缓存刷新失败: datasetId={}, name={}, error={}",
                            dataset.getId(), dataset.getName(), e.getMessage(), e);
                }
            }

            log.info("[DataBI][DatasetCacheRefreshJob] 缓存刷新完成: total={}, refreshed={}, failed={}",
                    datasets.size(), refreshedCount, failedCount);

        } catch (Exception e) {
            log.error("[DataBI][DatasetCacheRefreshJob] 缓存刷新任务执行异常", e);
        }
    }

    /**
     * 根据 CRON 表达式估算下次过期时间
     * <p>
     * 简化实现：默认 1 小时后过期。实际可根据 cron 表达式计算下次触发时间。
     */
    private LocalDateTime calculateExpireTime(String cronExpr) {
        // TODO: 使用 cron 解析库（如 cron-utils）计算精确的下次触发时间
        // 简化实现：默认 1 小时后过期
        return LocalDateTime.now().plusHours(1);
    }

}
