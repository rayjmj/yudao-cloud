-- =============================================
-- DataEase 映射表（组织/角色）
-- =============================================

CREATE TABLE IF NOT EXISTS `system_dataease_org_mapping` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `yudao_dept_id` bigint NOT NULL COMMENT 'yudao 部门 ID',
  `dataease_org_id` varchar(64) NOT NULL COMMENT 'DataEase 组织 ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dept_tenant` (`yudao_dept_id`,`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='DataEase 组织映射表';

CREATE TABLE IF NOT EXISTS `system_dataease_role_mapping` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `yudao_role_id` bigint NOT NULL COMMENT 'yudao 角色 ID',
  `dataease_role_id` varchar(64) NOT NULL COMMENT 'DataEase 角色 ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_tenant` (`yudao_role_id`,`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='DataEase 角色映射表';
