-- =============================================
-- DataEase 同步日志表
-- =============================================

CREATE TABLE IF NOT EXISTS `system_dataease_sync_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `job_id` varchar(64) NOT NULL COMMENT '同步批次号',
  `sync_type` varchar(32) NOT NULL COMMENT '同步类型：full/increment/check',
  `request_url` varchar(512) DEFAULT '' COMMENT '请求地址',
  `request_payload` longtext COMMENT '请求体',
  `response_body` longtext COMMENT '响应体',
  `success` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否成功',
  `attempt_count` int NOT NULL DEFAULT 0 COMMENT '请求次数（含首轮）',
  `http_status` int DEFAULT NULL COMMENT 'HTTP 状态码',
  `error_msg` varchar(2000) DEFAULT '' COMMENT '错误信息',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_job_tenant` (`job_id`,`tenant_id`),
  KEY `idx_sync_type_tenant` (`sync_type`,`tenant_id`),
  KEY `idx_start_time_tenant` (`start_time`,`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='DataEase 同步批次日志';
