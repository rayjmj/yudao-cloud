-- ----------------------------
-- HR 公告、新闻模块 SQL
-- 在 yudao-cloud 对应库中执行
-- 菜单挂载于 HR 系统一级菜单下（path='/hr'）
-- ----------------------------

-- ----------------------------
-- 1. HR 公告表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `hr_announcement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) NOT NULL COMMENT '公告标题',
  `content` text COMMENT '公告内容（富文本 HTML）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0=关闭 1=开启）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='HR 公告';

-- ----------------------------
-- 2. HR 新闻表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `hr_news` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) NOT NULL COMMENT '新闻标题',
  `summary` varchar(500) DEFAULT NULL COMMENT '摘要',
  `content` text COMMENT '新闻内容（富文本 HTML）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0=关闭 1=开启）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='HR 新闻';

-- ----------------------------
-- 3. 菜单 SQL（挂载于 HR 系统一级菜单下）
-- 与 meeting_room.sql 一致：先取 @hr_parent_id，再插入二级菜单及按钮权限
-- ----------------------------

-- 3.1 获取 HR 系统一级菜单 ID（path='/hr'）
SET @hr_parent_id = (SELECT id FROM system_menu WHERE path = '/hr' AND parent_id = 0 AND deleted = 0 LIMIT 1);

-- 3.2 公告（二级菜单）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted)
VALUES ('公告', '', 2, 40, @hr_parent_id, 'announcement', 'ep:bell', 'hr/announcement/index', NULL, 0, b'1', b'1', b'1', 'sys.menu.announcement', '1', NOW(), '1', NOW(), 0);

SET @announcement_menu_id = (SELECT id FROM system_menu WHERE path = 'announcement' AND parent_id = @hr_parent_id AND deleted = 0 LIMIT 1);

-- 3.3 公告 - 按钮权限
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted) VALUES
('公告查询', 'hr:announcement:query', 3, 1, @announcement_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('公告创建', 'hr:announcement:create', 3, 2, @announcement_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('公告更新', 'hr:announcement:update', 3, 3, @announcement_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('公告删除', 'hr:announcement:delete', 3, 4, @announcement_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0);

-- 3.4 新闻（二级菜单）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted)
VALUES ('新闻', '', 2, 50, @hr_parent_id, 'news', 'ep:document', 'hr/news/index', NULL, 0, b'1', b'1', b'1', 'sys.menu.news', '1', NOW(), '1', NOW(), 0);

SET @news_menu_id = (SELECT id FROM system_menu WHERE path = 'news' AND parent_id = @hr_parent_id AND deleted = 0 LIMIT 1);

-- 3.5 新闻 - 按钮权限
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted) VALUES
('新闻查询', 'hr:news:query', 3, 1, @news_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('新闻创建', 'hr:news:create', 3, 2, @news_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('新闻更新', 'hr:news:update', 3, 3, @news_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('新闻删除', 'hr:news:delete', 3, 4, @news_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0);
