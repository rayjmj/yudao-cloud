-- =============================================
-- DataEase 角色与授权初始化（按方案 7.5）
-- 目标：
-- 1) 让角色出现在「系统管理 -> 角色管理」页面（图一）
-- 2) 用户角色通过「系统管理 -> 用户管理 -> 分配角色」页面编辑（图二）
-- =============================================

SET @tenant_id = 1;

-- -------------------------------------------
-- 1) 创建角色（不存在才创建）
--    注：方案里的“超级管理员”通常对应现有 super_admin，不额外重复创建
-- -------------------------------------------

INSERT INTO `system_role` (`name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`,
                           `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT '数据平台管理员', 'dataease_platform_admin', 50, 1, '',
       0, 2, 'DataEase PlatformAdmin（全部模块）', 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
WHERE NOT EXISTS (
    SELECT 1 FROM `system_role`
    WHERE `code` = 'dataease_platform_admin' AND `tenant_id` = @tenant_id AND `deleted` = b'0'
);

INSERT INTO `system_role` (`name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`,
                           `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT '数据管理员', 'dataease_data_admin', 51, 1, '',
       0, 2, 'DataEase DataAdmin（数据源/数据集/发布）', 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
WHERE NOT EXISTS (
    SELECT 1 FROM `system_role`
    WHERE `code` = 'dataease_data_admin' AND `tenant_id` = @tenant_id AND `deleted` = b'0'
);

INSERT INTO `system_role` (`name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`,
                           `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT '分析师', 'dataease_analyst', 52, 1, '',
       0, 2, 'DataEase Analyst（设计器+仪表板维护）', 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
WHERE NOT EXISTS (
    SELECT 1 FROM `system_role`
    WHERE `code` = 'dataease_analyst' AND `tenant_id` = @tenant_id AND `deleted` = b'0'
);

INSERT INTO `system_role` (`name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`,
                           `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT '业务经理', 'dataease_viewer_manager', 53, 1, '',
       0, 2, 'DataEase ViewerManager（指定组织查看）', 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
WHERE NOT EXISTS (
    SELECT 1 FROM `system_role`
    WHERE `code` = 'dataease_viewer_manager' AND `tenant_id` = @tenant_id AND `deleted` = b'0'
);

INSERT INTO `system_role` (`name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`,
                           `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT '普通员工', 'dataease_viewer', 54, 1, '',
       0, 2, 'DataEase Viewer（只读查看）', 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
WHERE NOT EXISTS (
    SELECT 1 FROM `system_role`
    WHERE `code` = 'dataease_viewer' AND `tenant_id` = @tenant_id AND `deleted` = b'0'
);

SET @role_platform_admin = (SELECT `id` FROM `system_role` WHERE `code` = 'dataease_platform_admin' AND `tenant_id` = @tenant_id AND `deleted` = b'0' LIMIT 1);
SET @role_data_admin = (SELECT `id` FROM `system_role` WHERE `code` = 'dataease_data_admin' AND `tenant_id` = @tenant_id AND `deleted` = b'0' LIMIT 1);
SET @role_analyst = (SELECT `id` FROM `system_role` WHERE `code` = 'dataease_analyst' AND `tenant_id` = @tenant_id AND `deleted` = b'0' LIMIT 1);
SET @role_viewer_manager = (SELECT `id` FROM `system_role` WHERE `code` = 'dataease_viewer_manager' AND `tenant_id` = @tenant_id AND `deleted` = b'0' LIMIT 1);
SET @role_viewer = (SELECT `id` FROM `system_role` WHERE `code` = 'dataease_viewer' AND `tenant_id` = @tenant_id AND `deleted` = b'0' LIMIT 1);

SET @menu_dataease_access_id = (SELECT `id` FROM `system_menu` WHERE `permission` = 'system:dataease:access' AND `deleted` = b'0' LIMIT 1);
SET @menu_dataease_sync_id = (SELECT `id` FROM `system_menu` WHERE `permission` = 'system:dataease:sync' AND `deleted` = b'0' LIMIT 1);
SET @menu_dataease_dashboard_id = (SELECT `id` FROM `system_menu` WHERE `permission` = 'system:dataease:dashboard' AND `deleted` = b'0' LIMIT 1);
SET @menu_dataease_report_id = (SELECT `id` FROM `system_menu` WHERE `permission` = 'system:dataease:report' AND `deleted` = b'0' LIMIT 1);
SET @menu_dataease_dataset_id = (SELECT `id` FROM `system_menu` WHERE `permission` = 'system:dataease:dataset' AND `deleted` = b'0' LIMIT 1);
SET @menu_dataease_setting_id = (SELECT `id` FROM `system_menu` WHERE `permission` = 'system:dataease:setting' AND `deleted` = b'0' LIMIT 1);

-- -------------------------------------------
-- 2) 角色绑定权限（system_role_menu）
-- -------------------------------------------

-- 全部 DataEase 角色都有访问权限
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.role_id, @menu_dataease_access_id, 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
FROM (
    SELECT @role_platform_admin AS role_id
    UNION ALL SELECT @role_data_admin
    UNION ALL SELECT @role_analyst
    UNION ALL SELECT @role_viewer_manager
    UNION ALL SELECT @role_viewer
) r
WHERE r.role_id IS NOT NULL
  AND @menu_dataease_access_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.role_id AND rm.`menu_id` = @menu_dataease_access_id
      AND rm.`tenant_id` = @tenant_id AND rm.`deleted` = b'0'
  );

-- 全部 DataEase 角色默认具备大屏与报表入口
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.role_id, m.menu_id, 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
FROM (
    SELECT @role_platform_admin AS role_id
    UNION ALL SELECT @role_data_admin
    UNION ALL SELECT @role_analyst
    UNION ALL SELECT @role_viewer_manager
    UNION ALL SELECT @role_viewer
) r
JOIN (
    SELECT @menu_dataease_dashboard_id AS menu_id
    UNION ALL SELECT @menu_dataease_report_id
) m
WHERE r.role_id IS NOT NULL
  AND m.menu_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.role_id AND rm.`menu_id` = m.menu_id
      AND rm.`tenant_id` = @tenant_id AND rm.`deleted` = b'0'
  );

-- 平台管理员/数据管理员/分析师具备数据集入口
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.role_id, @menu_dataease_dataset_id, 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
FROM (
    SELECT @role_platform_admin AS role_id
    UNION ALL SELECT @role_data_admin
    UNION ALL SELECT @role_analyst
) r
WHERE r.role_id IS NOT NULL
  AND @menu_dataease_dataset_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.role_id AND rm.`menu_id` = @menu_dataease_dataset_id
      AND rm.`tenant_id` = @tenant_id AND rm.`deleted` = b'0'
  );

-- 平台管理员/数据管理员具备系统配置入口
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.role_id, @menu_dataease_setting_id, 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
FROM (
    SELECT @role_platform_admin AS role_id
    UNION ALL SELECT @role_data_admin
) r
WHERE r.role_id IS NOT NULL
  AND @menu_dataease_setting_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.role_id AND rm.`menu_id` = @menu_dataease_setting_id
      AND rm.`tenant_id` = @tenant_id AND rm.`deleted` = b'0'
  );

-- 仅平台管理员/数据管理员有同步权限
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.role_id, @menu_dataease_sync_id, 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
FROM (
    SELECT @role_platform_admin AS role_id
    UNION ALL SELECT @role_data_admin
) r
WHERE r.role_id IS NOT NULL
  AND @menu_dataease_sync_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.role_id AND rm.`menu_id` = @menu_dataease_sync_id
      AND rm.`tenant_id` = @tenant_id AND rm.`deleted` = b'0'
  );

-- -------------------------------------------
-- 3) 用户分配说明（走图二页面）
--    你可以在 UI 直接给用户勾选角色；下面是“可选批量模板”（默认注释）
-- -------------------------------------------
/*
DROP TEMPORARY TABLE IF EXISTS `tmp_dataease_user_role`;
CREATE TEMPORARY TABLE `tmp_dataease_user_role` (
  `username` varchar(30) NOT NULL,
  `role_code` varchar(100) NOT NULL
);

-- 示例：按需改动
INSERT INTO `tmp_dataease_user_role` (`username`, `role_code`) VALUES
  ('admin', 'dataease_platform_admin'),
  ('test', 'dataease_viewer');

INSERT INTO `system_user_role` (`user_id`, `role_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT u.`id`, r.`id`, 'admin', NOW(), 'admin', NOW(), b'0', @tenant_id
FROM `tmp_dataease_user_role` m
JOIN `system_users` u
  ON u.`username` = m.`username` AND u.`tenant_id` = @tenant_id AND u.`deleted` = b'0'
JOIN `system_role` r
  ON r.`code` = m.`role_code` AND r.`tenant_id` = @tenant_id AND r.`deleted` = b'0'
LEFT JOIN `system_user_role` ur
  ON ur.`user_id` = u.`id` AND ur.`role_id` = r.`id` AND ur.`tenant_id` = @tenant_id AND ur.`deleted` = b'0'
WHERE ur.`id` IS NULL;

DROP TEMPORARY TABLE IF EXISTS `tmp_dataease_user_role`;
*/

-- -------------------------------------------
-- 4) 校验
-- -------------------------------------------
SELECT `id`, `name`, `code`, `tenant_id`
FROM `system_role`
WHERE `tenant_id` = @tenant_id
  AND `deleted` = b'0'
  AND `code` IN (
    'dataease_platform_admin',
    'dataease_data_admin',
    'dataease_analyst',
    'dataease_viewer_manager',
    'dataease_viewer'
  )
ORDER BY `sort`;
