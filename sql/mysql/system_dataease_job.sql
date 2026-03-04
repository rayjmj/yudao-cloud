-- =============================================
-- DataEase 定时任务注册（统一归口到 基础设施 -> 定时任务）
-- =============================================

-- 先清理旧任务，避免重复
DELETE FROM `infra_job`
WHERE `id` IN (
  SELECT `id` FROM (
    SELECT `id`
    FROM `infra_job`
    WHERE `handler_name` IN ('dataEaseFullSyncJob', 'dataEaseIncrementSyncJob')
  ) t
);

-- 全量同步任务（默认暂停，建议手动触发或低频执行）
INSERT INTO `infra_job` (
  `name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
  `retry_count`, `retry_interval`, `monitor_timeout`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
  'DataEase 全量同步 Job', 2, 'dataEaseFullSyncJob', '', '0 0 2 * * ?',
  2, 1500, 0, '1', NOW(), '1', NOW(), b'0'
);

-- 增量同步任务（默认暂停，联调稳定后再启用）
INSERT INTO `infra_job` (
  `name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
  `retry_count`, `retry_interval`, `monitor_timeout`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
  'DataEase 增量同步 Job', 2, 'dataEaseIncrementSyncJob', '', '0 0/10 * * * ?',
  2, 1500, 0, '1', NOW(), '1', NOW(), b'0'
);

-- 说明：
-- 1) 任务创建后请在「基础设施 -> 定时任务」页面统一启停、改 cron、执行日志排查
-- 2) handler_name 必须与 @XxlJob("...") 一致
