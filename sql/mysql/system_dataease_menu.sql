-- =============================================
-- DataEase 集成 - 菜单权限
-- =============================================

-- 1. 顶层目录：数据分析
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    '数据分析', '', 1, 23, 0,
    '/dataease', 'ep:data-analysis', NULL, NULL,
    0, b'1', b'1', b'1', 'sys.menu.dataAnalysisRoot',
    'admin', NOW(), 'admin', NOW(), b'0'
);
SET @de_dir_id = LAST_INSERT_ID();

-- 2. 数字大屏（二级目录）
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    '数字大屏', '', 1, 1, @de_dir_id,
    'data-screen', 'ep:monitor', NULL, NULL,
    0, b'1', b'1', b'1', 'sys.menu.dataScreen', 'admin', NOW(), 'admin', NOW(), b'0'
);
SET @de_datav_dir_id = LAST_INSERT_ID();

-- 3. 总经理看板（数字大屏下，替换 YOUR_GM_DV_ID 为 DataEase 大屏实际 dv_id）
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    '总经理看板', 'system:dataease:dashboard:view', 2, 1, @de_datav_dir_id,
    '/dataease/embed?dvId=YOUR_GM_DV_ID&busiFlag=dataV', 'ep:data-analysis',
    'dataease/EmbedViewer', 'DataEaseEmbed',
    0, b'1', b'0', b'0', 'sys.menu.dataScreenGmBoard', 'admin', NOW(), 'admin', NOW(), b'0'
);

-- 4. 报表中心（二级目录）
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    '报表中心', '', 1, 2, @de_dir_id,
    'report-center', 'ep:pie-chart', NULL, NULL,
    0, b'1', b'1', b'1', 'sys.menu.reportCenter', 'admin', NOW(), 'admin', NOW(), b'0'
);
SET @de_report_dir_id = LAST_INSERT_ID();

-- 5. 销售业绩报表（报表中心下，替换 YOUR_SALES_DV_ID 为 DataEase 仪表板实际 dv_id）
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    '销售业绩报表', 'system:dataease:report:view', 2, 1, @de_report_dir_id,
    '/dataease/embed?dvId=YOUR_SALES_DV_ID&busiFlag=dashboard', 'ep:trend-charts',
    'dataease/EmbedViewer', 'DataEaseEmbed',
    0, b'1', b'0', b'0', 'sys.menu.salesReport', 'admin', NOW(), 'admin', NOW(), b'0'
);

-- 6. BI 管理目录与页面
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    'BI 管理', 'system:dataease:sync', 1, 10, @de_dir_id,
    'admin', 'ep:management', NULL, NULL,
    0, b'1', b'1', b'1', 'sys.menu.dataeaseAdmin', 'admin', NOW(), 'admin', NOW(), b'0'
);
SET @de_admin_dir_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES
    ('映射管理', 'system:dataease:mapping-manage', 2, 1, @de_admin_dir_id, 'mapping', 'ep:connection', 'dataease/admin/MappingManage', 'DataEaseMappingManage', 0, b'1', b'0', b'1', 'sys.menu.dataeaseMapping', 'admin', NOW(), 'admin', NOW(), b'0'),
    ('同步监控', 'system:dataease:sync-monitor', 2, 2, @de_admin_dir_id, 'sync', 'ep:refresh', 'dataease/admin/SyncMonitor', 'DataEaseSyncMonitor', 0, b'1', b'0', b'1', 'sys.menu.dataeaseSyncMonitor', 'admin', NOW(), 'admin', NOW(), b'0'),
    ('访问配置', 'system:dataease:access-config', 2, 3, @de_admin_dir_id, 'config', 'ep:setting', 'dataease/admin/AccessConfig', 'DataEaseAccessConfig', 0, b'1', b'0', b'1', 'sys.menu.dataeaseAccessConfig', 'admin', NOW(), 'admin', NOW(), b'0'),
    ('审计日志', 'system:dataease:audit-log', 2, 4, @de_admin_dir_id, 'audit', 'ep:document', 'dataease/admin/AuditLog', 'DataEaseAuditLog', 0, b'1', b'0', b'1', 'sys.menu.dataeaseAuditLog', 'admin', NOW(), 'admin', NOW(), b'0');

-- 7. 默认分配给超级管理员（role_id=1）
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 1, m.id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND (
    m.id = @de_dir_id
    OR m.id = @de_admin_dir_id
    OR m.id = @de_datav_dir_id
    OR m.id = @de_report_dir_id
    OR m.permission IN (
      'system:dataease:dashboard:view',
      'system:dataease:report:view',
      'system:dataease:sync',
      'system:dataease:mapping-manage',
      'system:dataease:sync-monitor',
      'system:dataease:access-config',
      'system:dataease:audit-log'
    )
  );

-- =============================================
-- 说明
-- =============================================
-- busiFlag: dataV=数据大屏, dashboard=仪表板
-- 新增大屏/报表页：在对应目录下 INSERT，path 格式：
--   /dataease/embed?dvId=实际ID&busiFlag=dataV  或  ...&busiFlag=dashboard
-- component 填 dataease/EmbedViewer
