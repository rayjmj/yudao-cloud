-- =============================================
-- DataEase 嵌入配置表（app_id、app_secret、chart_view_path，可 Web 编辑）
-- =============================================

CREATE TABLE IF NOT EXISTS `system_dataease_embed_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `app_id` varchar(128) NOT NULL DEFAULT '' COMMENT '嵌入式应用 APP ID（DataEase 系统设置 → 嵌入式管理）',
  `app_secret` varchar(256) NOT NULL DEFAULT '' COMMENT '嵌入式应用 APP Secret，不返回前端',
  `chart_view_path` varchar(256) NOT NULL DEFAULT '/#/chart-view' COMMENT '嵌入入口路径',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='DataEase 嵌入配置表';
