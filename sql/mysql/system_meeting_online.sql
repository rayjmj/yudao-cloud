-- ----------------------------
-- 在线会议模块 SQL（LiveKit）
-- 在 yudao-cloud 对应库中执行
-- ----------------------------

-- 1. 在线会议主表
CREATE TABLE IF NOT EXISTS `system_meeting` (
  `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tenant_id`     bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  `org_id`        bigint       NULL COMMENT '组织ID（可选）',
  `title`         varchar(255) NOT NULL COMMENT '会议主题',
  `description`   text         NULL COMMENT '会议描述/议程',
  `organizer_id`  bigint       NOT NULL COMMENT '发起人用户ID',
  `start_time`    datetime     NOT NULL COMMENT '计划开始时间',
  `end_time`      datetime     NOT NULL COMMENT '计划结束时间',
  `status`        varchar(32)  NOT NULL COMMENT '状态：SCHEDULED/ONGOING/ENDED/CANCELLED',
  `room_name`     varchar(255) NOT NULL COMMENT 'LiveKit 房间名（不可预测随机串）',
  `im_conversation_id` bigint  NULL COMMENT '关联的 IM 会话ID（如 Rocket.Chat rid）',
  `im_conversation_rid` varchar(128) NULL COMMENT 'IM 会话 RID（Rocket.Chat room id）',
  `is_recurring`  bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否周期性会议（0=否 1=是）',
  `recurrence_rule` varchar(512) NULL COMMENT '周期规则（RRULE 或 JSON）',
  `extra`         json         NULL COMMENT '扩展字段（如项目ID/任务ID/会议室ID等）',
  `creator`       varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`       varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`       bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_system_meeting_room_name` (`room_name`),
  KEY `idx_system_meeting_tenant_org_time` (`tenant_id`, `org_id`, `start_time`),
  KEY `idx_system_meeting_status_start` (`status`, `start_time`),
  KEY `idx_system_meeting_conv_time` (`im_conversation_id`, `start_time`),
  KEY `idx_system_meeting_conv_rid_time` (`im_conversation_rid`(64), `start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='在线会议主表';

-- 若 system_meeting 表已存在，补充 im_conversation_rid 字段（支持 IM 会话 RID）
-- ALTER TABLE `system_meeting` ADD COLUMN `im_conversation_rid` varchar(128) NULL COMMENT 'IM 会话 RID（Rocket.Chat room id）' AFTER `im_conversation_id`;
-- ALTER TABLE `system_meeting` ADD KEY `idx_system_meeting_conv_rid_time` (`im_conversation_rid`(64), `start_time`);


-- 2. 在线会议参与人表
CREATE TABLE IF NOT EXISTS `system_meeting_participant` (
  `id`           bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tenant_id`    bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  `meeting_id`   bigint       NOT NULL COMMENT '会议ID，关联 system_meeting.id',
  `user_id`      bigint       NULL COMMENT '内部用户ID',
  `external_email` varchar(255) NULL COMMENT '外部参会人邮箱',
  `external_name`  varchar(255) NULL COMMENT '外部参会人显示名',
  `role`         varchar(32)  NOT NULL COMMENT '角色：HOST/CO_HOST/ATTENDEE/VIEWER',
  `invite_status` varchar(32) NOT NULL DEFAULT 'INVITED' COMMENT '邀请状态：INVITED/ACCEPTED/DECLINED/TENTATIVE',
  `join_status`  varchar(32)  NOT NULL DEFAULT 'NOT_JOINED' COMMENT '参会状态：NOT_JOINED/JOINED/LEFT',
  `language_pref` varchar(32) NULL COMMENT '偏好语言（zh-CN/en-US/ja-JP 等）',
  `extra`        json         NULL COMMENT '扩展字段（如组织内外身份等）',
  `creator`      varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`      varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_system_meeting_participant_meeting` FOREIGN KEY (`meeting_id`) REFERENCES `system_meeting` (`id`),
  UNIQUE KEY `uk_system_meeting_participant_meeting_user` (`meeting_id`, `user_id`),
  KEY `idx_system_meeting_participant_meeting` (`meeting_id`),
  KEY `idx_system_meeting_participant_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='在线会议参与人';


-- 3. 在线会议转写记录表
CREATE TABLE IF NOT EXISTS `system_meeting_transcription` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  `meeting_id`      bigint       NOT NULL COMMENT '会议ID，关联 system_meeting.id',
  `room_name`       varchar(255) NOT NULL COMMENT 'LiveKit 房间名（冗余）',
  `speaker_id`      bigint       NULL COMMENT '说话人用户ID（内部用户时填）',
  `speaker_name`    varchar(255) NULL COMMENT '说话人名称（外部/展示用）',
  `language`        varchar(32)  NULL COMMENT '原文语言（zh/en/ja 等）',
  `start_time`      datetime     NOT NULL COMMENT '开始时间',
  `end_time`        datetime     NOT NULL COMMENT '结束时间',
  `text_original`   longtext     NOT NULL COMMENT '原文转写文本',
  `text_main_lang`  longtext     NULL COMMENT '翻译成会议主语言后的文本',
  `segment_index`   int          NOT NULL COMMENT '段落顺序号',
  `extra`           json         NULL COMMENT '扩展字段（置信度、词级时间戳等）',
  `creator`         varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`         varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_system_meeting_transcription_meeting` FOREIGN KEY (`meeting_id`) REFERENCES `system_meeting` (`id`),
  KEY `idx_system_meeting_transcription_meeting` (`meeting_id`),
  KEY `idx_system_meeting_transcription_room` (`room_name`),
  KEY `idx_system_meeting_transcription_seg` (`meeting_id`, `segment_index`),
  KEY `idx_system_meeting_transcription_time` (`meeting_id`, `start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='在线会议转写记录';


-- 4. 在线会议纪要表
CREATE TABLE IF NOT EXISTS `system_meeting_summary` (
  `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tenant_id`     bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  `meeting_id`    bigint       NOT NULL COMMENT '会议ID，关联 system_meeting.id',
  `language`      varchar(32)  NOT NULL COMMENT '纪要语言（zh-CN/en-US 等）',
  `summary`       longtext     NOT NULL COMMENT '整体摘要',
  `decisions`     longtext     NULL COMMENT '决议列表（JSON 或文本）',
  `action_items`  longtext     NULL COMMENT '行动项列表（JSON 或文本）',
  `generated_by`  varchar(128) NULL COMMENT '生成方式/模型（如 gpt-4.1/手工）',
  `generated_at`  datetime     NOT NULL COMMENT '生成时间',
  `extra`         json         NULL COMMENT '扩展字段（如风险提示、评分等）',
  `creator`       varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`       varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`       bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_system_meeting_summary_meeting` FOREIGN KEY (`meeting_id`) REFERENCES `system_meeting` (`id`),
  KEY `idx_system_meeting_summary_meeting_lang` (`meeting_id`, `language`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='在线会议纪要';


-- 5. IM 私聊 / 群聊通话记录表（即时语音/视频）
CREATE TABLE IF NOT EXISTS `system_im_call` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  `conversation_id` varchar(128) NOT NULL COMMENT 'IM 会话ID（如 Rocket.Chat rid）',
  `caller_id`       bigint       NOT NULL COMMENT '主叫用户ID',
  `callee_id`       bigint       NOT NULL COMMENT '被叫用户ID',
  `mode`            varchar(16)  NOT NULL COMMENT '通话模式：audio/video',
  `room_name`       varchar(255) NOT NULL COMMENT 'LiveKit 房间名',
  `status`          varchar(32)  NOT NULL COMMENT '通话状态：RINGING/IN_PROGRESS/ENDED/MISSED/REJECTED',
  `start_time`      datetime     NULL COMMENT '通话开始时间（接听时写入）',
  `end_time`        datetime     NULL COMMENT '通话结束时间',
  `duration_seconds` int         NULL COMMENT '通话时长（秒，结束时计算）',
  `reject_reason`    varchar(20) NULL COMMENT '拒绝原因：busy/declined/timeout（被叫拒绝或超时时）',
  `extra`           json         NULL COMMENT '扩展字段（如对端设备、网络质量等）',
  `creator`         varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`         varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_system_im_call_tenant_conv_time` (`tenant_id`, `conversation_id`, `create_time`),
  KEY `idx_system_im_call_caller` (`caller_id`, `create_time`),
  KEY `idx_system_im_call_callee` (`callee_id`, `create_time`),
  KEY `idx_system_im_call_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='IM 私聊/群聊通话记录';

-- 若 system_im_call 表已存在，补充 reject_reason 字段（来电冲突处理）
-- ALTER TABLE `system_im_call` ADD COLUMN `reject_reason` varchar(20) NULL COMMENT '拒绝原因：busy/declined/timeout' AFTER `duration_seconds`;

