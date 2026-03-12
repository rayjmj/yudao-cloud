-- ----------------------------
-- 会议室模块 SQL
-- 在 yudao-cloud 对应库中执行
-- 更新说明：预订会议与预约记录已合并为「会议室预订」一页
-- ----------------------------

-- ----------------------------
-- 1. 会议室表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `meeting_room` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) NOT NULL COMMENT '会议室名称',
  `location` varchar(128) DEFAULT NULL COMMENT '位置（如楼层/区域）',
  `capacity` int DEFAULT NULL COMMENT '容量（人数）',
  `equipment` varchar(256) DEFAULT NULL COMMENT '设备（投影/白板/电话等）',
  `need_approval` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否需要审批（0=否 1=是）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0=禁用 1=启用）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会议室';

-- ----------------------------
-- 如果表已存在，添加 need_approval 字段
-- 注意：如果字段已存在，执行会报错（可忽略）
-- 建议：先检查字段是否存在再执行
-- ----------------------------

-- 方案1：直接添加字段（如果字段已存在会报错）
ALTER TABLE `meeting_room`
ADD COLUMN `need_approval` bit(1) NOT NULL DEFAULT b'0'
COMMENT '是否需要审批（0=否 1=是）' AFTER `equipment`;

-- ----------------------------
-- 2. 预约记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `meeting_booking` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `room_id` bigint NOT NULL COMMENT '会议室ID',
  `title` varchar(128) NOT NULL COMMENT '会议主题',
  `booker_id` bigint NOT NULL COMMENT '预约人ID',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `repeat_type` tinyint NOT NULL DEFAULT 0 COMMENT '重复类型（0=不重复 1=每天 2=每周 3=每月）',
  `repeat_end_date` date DEFAULT NULL COMMENT '重复结束日期',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0=已取消 1=已预约 2=已签到 3=已结束）',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `meeting_id` bigint NULL COMMENT '关联的线上会议ID（system_meeting.id）',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_booker_id` (`booker_id`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_status` (`status`),
  KEY `idx_meeting_booking_meeting_id` (`meeting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会议室预约记录';

-- 若 meeting_booking 表已存在，补充 meeting_id 字段（线下会议室打通）
-- ALTER TABLE `meeting_booking` ADD COLUMN `meeting_id` bigint NULL COMMENT '关联的线上会议ID（system_meeting.id）' AFTER `remark`;
-- ALTER TABLE `meeting_booking` ADD KEY `idx_meeting_booking_meeting_id` (`meeting_id`);

-- ----------------------------
-- 3. 菜单 SQL（挂载于工作流程一级菜单下）
-- 菜单结构：工作流程 > 会议室(目录) > 会议室管理/会议室预订
-- 执行前请确保工作流程一级菜单已存在（name='工作流程', path='/bpm', id 通常为 1185）
-- 若表 system_menu 有 tenant_id 等字段，请按项目规范在 INSERT 中补全
-- ----------------------------

-- 3.1 获取工作流程一级菜单 ID（path='/bpm'），若未找到则使用 1185
SET @bpm_parent_id = (SELECT COALESCE(
  (SELECT id FROM system_menu WHERE path = '/bpm' AND parent_id = 0 AND deleted = 0 LIMIT 1),
  1185
));

-- 3.2 会议室（二级目录菜单，挂在工作流程下）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted)
VALUES ('会议室', '', 1, 15, @bpm_parent_id, 'meeting', 'ep:calendar', '', NULL, 0, b'1', b'1', b'1', 'sys.menu.meeting', '1', NOW(), '1', NOW(), 0);

-- 3.3 获取会议室二级菜单 ID
SET @meeting_parent_id = (SELECT id FROM system_menu WHERE path = 'meeting' AND parent_id = @bpm_parent_id AND deleted = 0 ORDER BY id DESC LIMIT 1);

-- 3.4 会议室管理（挂载到会议室二级菜单下）
-- component 必须与前端 views 路径一致：views/hr/meeting/room/index.vue -> hr/meeting/room/index
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted)
VALUES ('会议室管理', 'hr:meeting-room:query', 2, 10, @meeting_parent_id, 'meeting-room', 'ep:office-building', 'hr/meeting/room/index', NULL, 0, b'1', b'1', b'1', 'sys.menu.meetingRoom', '1', NOW(), '1', NOW(), 0);

-- 3.5 会议室管理 - 按钮权限
SET @meeting_room_menu_id = (SELECT id FROM system_menu WHERE path = 'meeting-room' AND parent_id = @meeting_parent_id AND deleted = 0 LIMIT 1);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted) VALUES
('会议室查询', 'hr:meeting-room:query', 3, 1, @meeting_room_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('会议室新增', 'hr:meeting-room:create', 3, 2, @meeting_room_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('会议室修改', 'hr:meeting-room:update', 3, 3, @meeting_room_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('会议室删除', 'hr:meeting-room:delete', 3, 4, @meeting_room_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0);

-- 3.6 会议室预订（合并：预订会议 + 预约记录，Tab「会议室」「我的预约」，挂载到会议室二级菜单下）
-- component 必须与前端 views 路径一致：views/hr/meeting/booking/index.vue -> hr/meeting/booking/index
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted)
VALUES ('会议室预订', 'hr:meeting-booking:query', 2, 20, @meeting_parent_id, 'booking', 'ep:calendar', 'hr/meeting/booking/index', NULL, 0, b'1', b'1', b'1', 'sys.menu.meetingBooking', '1', NOW(), '1', NOW(), 0);

-- 3.7 会议室预订 - 按钮权限
SET @meeting_booking_menu_id = (SELECT id FROM system_menu WHERE path = 'booking' AND parent_id = @meeting_parent_id AND deleted = 0 LIMIT 1);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted) VALUES
('预约查询', 'hr:meeting-booking:query', 3, 1, @meeting_booking_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0),
('预约取消', 'hr:meeting-booking:cancel', 3, 2, @meeting_booking_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0);

-- =============================================
-- 4. 定时任务注册（会议开始前提醒）
-- 在「基础设施 → 定时任务」页面统一管理
-- =============================================
DELETE FROM `infra_job` WHERE `handler_name` = 'meetingRemindJob';
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
    `retry_count`, `retry_interval`, `monitor_timeout`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('会议开始前提醒 Job', 1, 'meetingRemindJob', '', '0 0/5 * * * ?',
    1, 0, 0, '1', NOW(), '1', NOW(), b'0');
