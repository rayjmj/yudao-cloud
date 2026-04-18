-- =============================================
-- DataBI 数据中心模块 — 菜单权限 SQL
-- 包含：可见菜单 + 权限按钮 + 隐藏页面路由
-- =============================================

-- =============================================
-- 1. 一级目录：数据中心
-- =============================================
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('数据中心', '', 1, 25, 0, '/databi', 'ep:data-analysis', '', '', 0, b'1', b'0', b'1', '1', NOW(), '1', NOW(), b'0');
SET @databi_root_id = LAST_INSERT_ID();

-- =============================================
-- 2. 报表展示（sort 10~99，普通业务用户可见）
-- =============================================

-- 2.1 我的报表（列表页，展示已发布且有权限的仪表盘）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('我的报表', '', 2, 10, @databi_root_id, 'my-report', 'ep:document', 'databi/viewer/dashboard/index', 'DatabiMyReport', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @my_report_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查看报表', 'databi:dashboard:query', 3, 1, @my_report_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 2.2 数据大屏展示（列表页，展示已发布且有权限的大屏）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('数据大屏', '', 2, 20, @databi_root_id, 'my-screen', 'ep:monitor', 'databi/viewer/screen/index', 'DatabiMyScreen', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @my_screen_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查看大屏', 'databi:screen:query', 3, 1, @my_screen_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- =============================================
-- 3. 报表开发（sort 100~199，报表开发者/管理员可见）
-- =============================================
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('报表开发', '', 1, 100, @databi_root_id, 'develop', 'ep:edit', '', '', 0, b'1', b'0', b'1', '1', NOW(), '1', NOW(), b'0');
SET @develop_dir_id = LAST_INSERT_ID();

-- 3.1 数据源管理
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('数据源管理', '', 2, 100, @develop_dir_id, 'datasource', 'ep:coin', 'databi/datasource/index', 'DatabiDatasource', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @datasource_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:datasource:query', 3, 1, @datasource_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:datasource:create', 3, 2, @datasource_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:datasource:update', 3, 3, @datasource_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:datasource:delete', 3, 4, @datasource_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('同步表结构', 'databi:datasource:sync', 3, 5, @datasource_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 3.2 数据集管理
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('数据集管理', '', 2, 110, @develop_dir_id, 'dataset', 'ep:folder-opened', 'databi/dataset/index', 'DatabiDataset', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @dataset_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:dataset:query', 3, 1, @dataset_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:dataset:create', 3, 2, @dataset_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:dataset:update', 3, 3, @dataset_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:dataset:delete', 3, 4, @dataset_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('数据预览', 'databi:dataset:preview', 3, 5, @dataset_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 3.3 图表管理（已移除，改用 luck-report 报表引擎，见 luck_report_menu.sql）

-- 3.4 仪表盘管理
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('仪表盘管理', '', 2, 130, @develop_dir_id, 'dashboard', 'ep:data-board', 'databi/dashboard/index', 'DatabiDashboard', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @dashboard_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:dashboard:query', 3, 1, @dashboard_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:dashboard:create', 3, 2, @dashboard_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:dashboard:update', 3, 3, @dashboard_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:dashboard:delete', 3, 4, @dashboard_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('发布', 'databi:dashboard:publish', 3, 5, @dashboard_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('分享', 'databi:share:create', 3, 6, @dashboard_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 3.5 大屏管理
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('大屏管理', '', 2, 140, @develop_dir_id, 'screen', 'ep:monitor', 'databi/screen/index', 'DatabiScreen', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @screen_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:screen:query', 3, 1, @screen_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:screen:create', 3, 2, @screen_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:screen:update', 3, 3, @screen_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:screen:delete', 3, 4, @screen_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('发布', 'databi:screen:publish', 3, 5, @screen_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('分享', 'databi:share:create', 3, 6, @screen_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 3.6 数据填报
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('数据填报', '', 2, 150, @develop_dir_id, 'entry', 'ep:edit-pen', 'databi/entry/form/index', 'DatabiEntryForm', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @entry_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:entry:query', 3, 1, @entry_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:entry:create', 3, 2, @entry_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:entry:update', 3, 3, @entry_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:entry:delete', 3, 4, @entry_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 3.7 模板市场
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('模板市场', '', 2, 160, @develop_dir_id, 'template', 'ep:files', 'databi/template/index', 'DatabiTemplate', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @template_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:template:query', 3, 1, @template_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:template:create', 3, 2, @template_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:template:delete', 3, 3, @template_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('导入', 'databi:template:import', 3, 4, @template_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('导出', 'databi:template:export', 3, 5, @template_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 3.8 定时报告
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('定时报告', '', 2, 170, @develop_dir_id, 'report', 'ep:alarm-clock', 'databi/report/index', 'DatabiReport', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @report_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:report:query', 3, 1, @report_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:report:create', 3, 2, @report_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:report:update', 3, 3, @report_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:report:delete', 3, 4, @report_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('发送', 'databi:report:send', 3, 5, @report_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 3.9 血缘分析
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('血缘分析', '', 2, 180, @develop_dir_id, 'lineage', 'ep:share', 'databi/lineage/index', 'DatabiLineage', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @lineage_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:lineage:query', 3, 1, @lineage_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- =============================================
-- 4. 系统设置（sort 200~，管理员可见）
-- =============================================
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('系统设置', '', 1, 200, @databi_root_id, 'setting', 'ep:setting', '', '', 0, b'1', b'0', b'1', '1', NOW(), '1', NOW(), b'0');
SET @setting_dir_id = LAST_INSERT_ID();

-- 4.1 告警管理
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('告警管理', '', 2, 200, @setting_dir_id, 'alert', 'ep:bell', 'databi/alert/index', 'DatabiAlert', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @alert_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:alert:query', 3, 1, @alert_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:alert:create', 3, 2, @alert_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:alert:update', 3, 3, @alert_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:alert:delete', 3, 4, @alert_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 4.2 权限管理
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('权限管理', '', 2, 210, @setting_dir_id, 'permission', 'ep:lock', 'databi/permission/index', 'DatabiPermission', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @permission_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:permission:query', 3, 1, @permission_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:permission:update', 3, 2, @permission_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:permission:delete', 3, 3, @permission_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 4.3 外观主题
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('外观主题', '', 2, 220, @setting_dir_id, 'theme', 'ep:brush', 'databi/theme/index', 'DatabiTheme', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @theme_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:theme:query', 3, 1, @theme_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:theme:create', 3, 2, @theme_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('编辑', 'databi:theme:update', 3, 3, @theme_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:theme:delete', 3, 4, @theme_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 4.4 字体管理
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('字体管理', '', 2, 230, @setting_dir_id, 'font', 'ep:edit', 'databi/font/index', 'DatabiFont', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @font_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:font:query', 3, 1, @font_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('上传', 'databi:font:create', 3, 2, @font_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('删除', 'databi:font:delete', 3, 3, @font_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 4.5 插件管理
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('插件管理', '', 2, 240, @setting_dir_id, 'plugin', 'ep:connection', 'databi/plugin/index', 'DatabiPlugin', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @plugin_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:plugin:query', 3, 1, @plugin_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('创建', 'databi:plugin:create', 3, 2, @plugin_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('启用/禁用', 'databi:plugin:update', 3, 3, @plugin_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 4.6 操作审计
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('操作审计', '', 2, 250, @setting_dir_id, 'audit', 'ep:document', 'databi/audit/index', 'DatabiAudit', 0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @audit_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('查询', 'databi:audit:query', 3, 1, @audit_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('导出', 'databi:audit:export', 3, 2, @audit_menu_id, '', '', '', '', 0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- =============================================
-- 5. 隐藏页面路由（visible=b'0'，不在侧边栏显示，
--    供 router.push() 跳转使用）
--    直接挂在 @databi_root_id 下，路径拼接为 /databi/{path}
-- =============================================

-- 5.1 图表设计器（已移除，图表功能由 luck-report 替代）

-- 5.2 仪表盘设计器 → /databi/dashboard/design
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('仪表盘设计', '', 2, 1002, @databi_root_id, 'dashboard/design', '', 'databi/dashboard/design/index', 'DatabiDashboardDesign', 0, b'0', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 5.3 仪表盘预览 → /databi/dashboard/preview
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('仪表盘预览', '', 2, 1003, @databi_root_id, 'dashboard/preview', '', 'databi/dashboard/preview/index', 'DatabiDashboardPreview', 0, b'0', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 5.4 大屏设计器 → /databi/screen/design
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('大屏设计', '', 2, 1004, @databi_root_id, 'screen/design', '', 'databi/screen/design/index', 'DatabiScreenDesign', 0, b'0', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 5.5 大屏预览 → /databi/screen/preview
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('大屏预览', '', 2, 1005, @databi_root_id, 'screen/preview', '', 'databi/screen/preview/index', 'DatabiScreenPreview', 0, b'0', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 5.6 报表查看页 → /databi/viewer/dashboard/view
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('报表查看', '', 2, 1006, @databi_root_id, 'viewer/dashboard/view', '', 'databi/viewer/dashboard/view', 'DatabiDashboardView', 0, b'0', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 5.7 大屏查看页 → /databi/viewer/screen/view
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('大屏查看', '', 2, 1007, @databi_root_id, 'viewer/screen/view', '', 'databi/viewer/screen/view', 'DatabiScreenView', 0, b'0', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 5.8 填报任务 → /databi/entry/task
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('填报任务', '', 2, 1008, @databi_root_id, 'entry/task', '', 'databi/entry/task/index', 'DatabiEntryTask', 0, b'0', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 5.9 填报记录 → /databi/entry/record
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('填报记录', '', 2, 1009, @databi_root_id, 'entry/record', '', 'databi/entry/record/index', 'DatabiEntryRecord', 0, b'0', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- =============================================
-- 6. 分配给超级管理员 (role_id = 1)
-- =============================================
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND (
    m.path LIKE '%databi%'
    OR m.component LIKE 'databi/%'
    OR m.permission LIKE 'databi:%'
  )
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu rm
    WHERE rm.role_id = 1 AND rm.menu_id = m.id AND rm.deleted = b'0'
  );


  -- =============================================                                                                                                           
  -- DataBI 清理脚本                                                                                                                                         
  -- 1. 删除菜单和按钮（含角色关联）                                                                                                                         
  -- 2. 删除所有 databi_ 表                                                                                                                                  
  -- =============================================                                                                                                           
                                                                                                                                                             
  -- =============================================                                                                                                           
  -- 第一步：删除 system_role_menu 中的 databi 关联                                                                                                          
  -- =============================================                                                                                                           
  -- DELETE FROM system_role_menu                                                                                                                               
  -- WHERE menu_id IN (                                                                                                                                         
  --     SELECT id FROM system_menu                                                                                                                           
  --     WHERE deleted = b'0'                                                                                                                                   
  --       AND (                                                                                                                                              
  --           path LIKE '%databi%'                                                                                                                             
  --           OR component LIKE 'databi/%'                                                                                                                     
  --           OR permission LIKE 'databi:%'                                                                                                                    
  --           OR component_name LIKE 'Databi%'                                                                                                                 
  --       )                                                                                                                                                    
  -- );                                                                                                                                                       
                                                                                                                                                             
  -- -- =============================================                                                                                                         
  -- -- 第二步：删除所有 databi 菜单和按钮
  -- -- （先删子节点，再删父节点，避免外键/逻辑顺序问题）                                                                                                       
  -- -- =============================================                                                                                                           
                                                                                                                                                             
  -- -- 删除三级按钮（type=3，permission 含 databi:）                                                                                                           
  -- DELETE FROM system_menu
  -- WHERE permission LIKE 'databi:%';                                                                                                                          
                                                                                                                                                             
  -- -- 删除二级菜单（component 含 databi/）                                                                                                                    
  -- DELETE FROM system_menu                                                                                                                                    
  -- WHERE component LIKE 'databi/%'                                                                                                                            
  --    OR component_name LIKE 'Databi%';                                                                                                                       
                                                                                                                                                             
  -- -- 删除隐藏路由页（path 含 databi 且挂在根节点下）                                                                                                         
  -- DELETE FROM system_menu
  -- WHERE path LIKE '%databi%'                                                                                                                                 
  --   AND parent_id IN (
  --       SELECT id FROM (SELECT id FROM system_menu WHERE path = '/databi') t                                                                                 
  --   );                                                                                                                                                       
                                                                                                                                                             
  -- -- 删除一级目录（数据中心根节点）                                                                                                                          
  -- DELETE FROM system_menu                                                                                                                                    
  -- WHERE path = '/databi'                                                                                                                                     
  --   AND type = 1;                                                                                                                                            
                                                                                                                                                             
  -- -- =============================================                                                                                                           
  -- -- 第三步：DROP 所有 databi_ 业务表                                                                                                                        
  -- -- =============================================                                                                                                           
   
  -- -- 先删有外键依赖关系的子表                                                                                                                                
  -- DROP TABLE IF EXISTS `databi_mobile_layout`;
  -- DROP TABLE IF EXISTS `databi_audit_log`;                                                                                                                   
  -- DROP TABLE IF EXISTS `databi_alert_log`;
  -- DROP TABLE IF EXISTS `databi_alert_rule`;                                                                                                                  
  -- DROP TABLE IF EXISTS `databi_entry_record`;
  -- DROP TABLE IF EXISTS `databi_entry_task`;                                                                                                                  
  -- DROP TABLE IF EXISTS `databi_entry_form`;                                                                                                                  
  -- DROP TABLE IF EXISTS `databi_column_permission`;                                                                                                           
  -- DROP TABLE IF EXISTS `databi_row_permission`;                                                                                                              
  -- DROP TABLE IF EXISTS `databi_share_internal`;                                                                                                              
  -- DROP TABLE IF EXISTS `databi_share_link`;                                                                                                                  
  -- DROP TABLE IF EXISTS `databi_favorite`;                                                                                                                    
  -- DROP TABLE IF EXISTS `databi_report_schedule`;                                                                                                             
  -- DROP TABLE IF EXISTS `databi_screen_component`;                                                                                                            
  -- DROP TABLE IF EXISTS `databi_screen`;                                                                                                                      
  -- DROP TABLE IF EXISTS `databi_template`;                                                                                                                    
  -- DROP TABLE IF EXISTS `databi_folder`;                                                                                                                      
  -- DROP TABLE IF EXISTS `databi_dataset_cache`;                                                                                                               
  -- DROP TABLE IF EXISTS `databi_permission`;                                                                                                                  
  -- DROP TABLE IF EXISTS `databi_dashboard_widget`;                                                                                                            
  -- DROP TABLE IF EXISTS `databi_dashboard`;                                                                                                                   
  -- DROP TABLE IF EXISTS `databi_chart`;
  -- DROP TABLE IF EXISTS `databi_dataset_field`;                                                                                                               
  -- DROP TABLE IF EXISTS `databi_dataset`;                                                                                                                     
  -- DROP TABLE IF EXISTS `databi_field_meta`;                                                                                                                  
  -- DROP TABLE IF EXISTS `databi_table_meta`;                                                                                                                  
  -- DROP TABLE IF EXISTS `databi_datasource`;                                                                                                                  
  -- DROP TABLE IF EXISTS `databi_plugin`;                                                                                                                      
  -- DROP TABLE IF EXISTS `databi_theme`;                                                                                                                       
  -- DROP TABLE IF EXISTS `databi_custom_font`;