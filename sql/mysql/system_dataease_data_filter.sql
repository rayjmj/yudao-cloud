-- =============================================
-- DataEase 数据权限过滤配置（系统变量 ID 存储，同步系统变量后自动写入，无需改 yaml）
-- =============================================

CREATE TABLE IF NOT EXISTS `system_dataease_data_filter` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `enabled` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否启用数据权限过滤',
  `dept_id_variable_id` varchar(64) DEFAULT '' COMMENT 'dept_id 系统变量 ID',
  `data_scope_variable_id` varchar(64) DEFAULT '' COMMENT 'data_scope 系统变量 ID',
  `data_scope_dept_ids_variable_id` varchar(64) DEFAULT '' COMMENT 'data_scope_dept_ids 系统变量 ID',
  `user_id_variable_id` varchar(64) DEFAULT '' COMMENT 'user_id 系统变量 ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='DataEase 数据权限过滤配置';
