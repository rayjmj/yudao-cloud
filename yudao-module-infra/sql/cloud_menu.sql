-- 云盘模块菜单和权限配置 SQL
-- 企业云盘作为一级菜单，与基础设施平级

-- ----------------------------
-- 企业云盘菜单（一级菜单，parent_id=0）
-- ----------------------------

-- 一级菜单：企业云盘（与基础设施平级）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('企业云盘', '', 1, 3, 0, '/cloud', 'ep:folder', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 获取刚插入的菜单ID
SET @cloud_menu_id = LAST_INSERT_ID();

-- 二级菜单：我的云盘
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('我的云盘', 'infra:cloud:my', 2, 1, @cloud_menu_id, 'my', 'ep:user', 'infra/cloud/my/index', 'CloudMy', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：部门云盘
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('部门云盘', 'infra:cloud:dept', 2, 2, @cloud_menu_id, 'dept', 'ep:office-building', 'infra/cloud/dept/index', 'CloudDept', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：企业空间（改名避免与一级菜单混淆）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('企业空间', 'infra:cloud:enterprise', 2, 3, @cloud_menu_id, 'enterprise', 'ep:home-filled', 'infra/cloud/enterprise/index', 'CloudEnterprise', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：我的分享
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('我的分享', 'infra:cloud:share', 2, 4, @cloud_menu_id, 'share', 'ep:share', 'infra/cloud/share/index', 'CloudShare', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：回收站
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('回收站', 'infra:cloud:recycle', 2, 5, @cloud_menu_id, 'recycle', 'ep:delete', 'infra/cloud/recycle/index', 'CloudRecycle', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- ----------------------------
-- 云盘权限按钮 - 我的云盘
-- ----------------------------

-- 获取"我的云盘"菜单ID
SET @my_menu_id = (SELECT id FROM system_menu WHERE name = '我的云盘' AND parent_id = @cloud_menu_id);

-- 我的云盘权限按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('文件夹查询', 'infra:cloud:folder:query', 3, 1, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件夹创建', 'infra:cloud:folder:create', 3, 2, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件夹更新', 'infra:cloud:folder:update', 3, 3, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件夹删除', 'infra:cloud:folder:delete', 3, 4, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件查询', 'infra:cloud:file:query', 3, 5, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件上传', 'infra:cloud:file:create', 3, 6, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件更新', 'infra:cloud:file:update', 3, 7, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件删除', 'infra:cloud:file:delete', 3, 8, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件下载', 'infra:cloud:file:download', 3, 9, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- ----------------------------
-- 云盘权限按钮 - 部门云盘
-- ----------------------------

-- 获取"部门云盘"菜单ID
SET @dept_menu_id = (SELECT id FROM system_menu WHERE name = '部门云盘' AND parent_id = @cloud_menu_id);

-- 部门云盘权限按钮（部门
成员默认有查看和下载权限，上传/编辑/删除需单独配置）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('部门文件查询', 'infra:cloud:dept:query', 3, 1, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('部门文件上传', 'infra:cloud:dept:create', 3, 2, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('部门文件更新', 'infra:cloud:dept:update', 3, 3, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('部门文件删除', 'infra:cloud:dept:delete', 3, 4, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('部门文件下载', 'infra:cloud:dept:download', 3, 5, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');
-- ----------------------------
-- 云盘权限按钮 - 我的分享
-- ----------------------------

-- 获取"我的分享"菜单ID
SET @share_menu_id = (SELECT id FROM system_menu WHERE name = '我的分享' AND parent_id = @cloud_menu_id);

-- 分享权限按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('分享查询', 'infra:cloud:share:query', 3, 1, @share_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('分享创建', 'infra:cloud:share:create', 3, 2, @share_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('分享更新', 'infra:cloud:share:update', 3, 3, @share_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('分享删除', 'infra:cloud:share:delete', 3, 4, @share_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- ----------------------------
-- 云盘权限按钮 - 回收站
-- ----------------------------

-- 获取"回收站"菜单ID
SET @recycle_menu_id = (SELECT id FROM system_menu WHERE name = '回收站' AND parent_id = @cloud_menu_id);

-- 回收站权限按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('回收站查询', 'infra:cloud:recycle:query', 3, 1, @recycle_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('回收站恢复', 'infra:cloud:recycle:restore', 3, 2, @recycle_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('回收站删除', 'infra:cloud:recycle:delete', 3, 3, @recycle_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('清空回收站', 'infra:cloud:recycle:clear', 3, 4, @recycle_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- ----------------------------
-- 云盘权限按钮 - 企业空间
-- ----------------------------

-- 获取"企业空间"菜单ID
SET @enterprise_menu_id = (SELECT id FROM system_menu WHERE name = '企业空间' AND parent_id = @cloud_menu_id);

-- 企业空间权限按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('企业文件查询', 'infra:cloud:enterprise:query', 3, 1, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('企业文件上传', 'infra:cloud:enterprise:create', 3, 2, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('企业文件更新', 'infra:cloud:enterprise:update', 3, 3, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('企业文件删除', 'infra:cloud:enterprise:delete', 3, 4, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('企业文件下载', 'infra:cloud:enterprise:download', 3, 5, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('权限查询', 'infra:cloud:permission:query', 3, 6, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('权限创建', 'infra:cloud:permission:create', 3, 7, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('权限更新', 'infra:cloud:permission:update', 3, 8, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('权限删除', 'infra:cloud:permission:delete', 3, 9, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');
