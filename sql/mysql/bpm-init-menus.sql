-- =============================================
-- BPM 审批流初始化菜单（OA行政 / HR人事 / CRM合规 / ERP运营）
-- 挂在「流程管理」目录下，与「初始化考勤流程」同级
-- 说明：费用报销 / 付款申请等业务列表页已移除，待对接审批业务表单时再挂菜单
-- =============================================

SET @bpm_manager_id = (SELECT id FROM system_menu WHERE name = '流程管理' AND deleted = b'0' LIMIT 1);

-- OA行政审批初始化
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('OA行政初始化', 'bpm:init-oa-admin:page', 2, 101, @bpm_manager_id, 'init-oa-admin', 'ep:stamp', 'bpm/initOaAdmin/index', 'BpmInitOaAdmin', 0, b'1', b'0', b'1', 'sys.menu.initOaAdmin', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR人事审批初始化
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('HR人事初始化', 'bpm:init-hr:page', 2, 102, @bpm_manager_id, 'init-hr', 'ep:user', 'bpm/initHr/index', 'BpmInitHr', 0, b'1', b'0', b'1', 'sys.menu.initHr', 'admin', NOW(), 'admin', NOW(), b'0');

-- CRM合规审批初始化
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('CRM合规初始化', 'bpm:init-crm-compliance:page', 2, 103, @bpm_manager_id, 'init-crm-compliance', 'ep:document-checked', 'bpm/initCrmCompliance/index', 'BpmInitCrmCompliance', 0, b'1', b'0', b'1', 'sys.menu.initCrmCompliance', 'admin', NOW(), 'admin', NOW(), b'0');

-- ERP运营审批初始化
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('ERP运营初始化', 'bpm:init-erp-operation:page', 2, 104, @bpm_manager_id, 'init-erp-operation', 'ep:goods', 'bpm/initErpOperation/index', 'BpmInitErpOperation', 0, b'1', b'0', b'1', 'sys.menu.initErpOperation', 'admin', NOW(), 'admin', NOW(), b'0');

-- 给超级管理员角色分配权限
SET @super_admin_role_id = (SELECT id FROM system_role WHERE code = 'super_admin' AND deleted = b'0' LIMIT 1);

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @super_admin_role_id, id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM system_menu
WHERE `component_name` IN ('BpmInitOaAdmin', 'BpmInitHr', 'BpmInitCrmCompliance', 'BpmInitErpOperation')
AND deleted = b'0';
