-- 会议录制记录表（独立于企业云盘，不写入 infra_cloud_file）
-- 录制文件保存到 Web 端配置的云盘存储（OSS），但使用独立路径 meeting-recordings/，不显示在企业云盘模块
CREATE TABLE IF NOT EXISTS `system_meeting_recording` (
  `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tenant_id`     bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  `meeting_id`    bigint       NOT NULL COMMENT '会议ID',
  `egress_id`     varchar(64)  NOT NULL COMMENT 'LiveKit Egress 任务ID',
  `file_url`     varchar(512) NULL COMMENT '录制文件 URL（OSS 独立路径，不在云盘文件夹树中）',
  `status`        varchar(32)  NOT NULL DEFAULT 'STARTING' COMMENT '状态：STARTING/RUNNING/COMPLETED/FAILED',
  `creator`       varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`       varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`       bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_meeting_recording_meeting` (`meeting_id`),
  KEY `idx_meeting_recording_egress` (`egress_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会议录制记录（独立存储，不显示在企业云盘）';
