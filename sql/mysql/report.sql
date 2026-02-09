-- =============================================
-- 汇报模块 DDL + 初始化数据
-- =============================================

-- ----------------------------
-- 1. 汇报模板表
-- ----------------------------
DROP TABLE IF EXISTS `bpm_report_template`;
CREATE TABLE `bpm_report_template` (
    `id`                   bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`                 varchar(100) NOT NULL                COMMENT '模板名称',
    `type`                 tinyint      NOT NULL                COMMENT '类型：1=日报 2=周报 3=月报 4=自主汇报 5=营业报告 6=销售业绩',
    `icon`                 varchar(64)  NOT NULL DEFAULT ''     COMMENT '图标标识',
    `description`          varchar(500) NOT NULL DEFAULT ''     COMMENT '模板说明',
    `fields`               json         NOT NULL                COMMENT '模板字段定义（JSON 数组）',
    `default_receiver_ids` varchar(1024) NOT NULL DEFAULT '[]'  COMMENT '默认接收人 ID 列表（JSON 数组）',
    `remind_enabled`       bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否开启定时提醒',
    `remind_cron`          varchar(64)  NOT NULL DEFAULT ''     COMMENT '提醒 CRON 表达式',
    `remind_time`          varchar(16)  NOT NULL DEFAULT ''     COMMENT '提醒时间（如 18:00）',
    `status`               tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0=启用 1=禁用',
    `sort`                 int          NOT NULL DEFAULT 0      COMMENT '排序',
    `tenant_id`            bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    `creator`              varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`          datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`              varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`          datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`              bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='汇报模板表';

-- ----------------------------
-- 2. 汇报记录表
-- ----------------------------
DROP TABLE IF EXISTS `bpm_report`;
CREATE TABLE `bpm_report` (
    `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `template_id`   bigint       NOT NULL                COMMENT '模板 ID',
    `user_id`       bigint       NOT NULL                COMMENT '提交人',
    `title`         varchar(200) NOT NULL DEFAULT ''     COMMENT '汇报标题',
    `content`       json         NOT NULL                COMMENT '汇报内容（JSON，与模板 fields 对应）',
    `report_date`   date         NOT NULL                COMMENT '汇报日期',
    `status`        tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0=草稿 1=已提交',
    `read_count`    int          NOT NULL DEFAULT 0      COMMENT '已读人数',
    `comment_count` int          NOT NULL DEFAULT 0      COMMENT '评论数',
    `tenant_id`     bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    `creator`       varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`       varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_template_id` (`template_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_report_date` (`report_date`)
) ENGINE=InnoDB COMMENT='汇报记录表';

-- ----------------------------
-- 3. 汇报接收人表
-- ----------------------------
DROP TABLE IF EXISTS `bpm_report_receiver`;
CREATE TABLE `bpm_report_receiver` (
    `id`          bigint   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `report_id`   bigint   NOT NULL                COMMENT '汇报 ID',
    `user_id`     bigint   NOT NULL                COMMENT '接收人',
    `read_status` tinyint  NOT NULL DEFAULT 0      COMMENT '阅读状态：0=未读 1=已读',
    `read_time`   datetime NULL                    COMMENT '阅读时间',
    `tenant_id`   bigint   NOT NULL DEFAULT 0      COMMENT '租户编号',
    `creator`     varchar(64) NULL DEFAULT ''      COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64) NULL DEFAULT ''      COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     bit(1)   NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_report_id` (`report_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB COMMENT='汇报接收人表';

-- ----------------------------
-- 4. 汇报评论表
-- ----------------------------
DROP TABLE IF EXISTS `bpm_report_comment`;
CREATE TABLE `bpm_report_comment` (
    `id`          bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `report_id`   bigint        NOT NULL                COMMENT '汇报 ID',
    `user_id`     bigint        NOT NULL                COMMENT '评论人',
    `content`     varchar(2000) NOT NULL                COMMENT '评论内容',
    `parent_id`   bigint        NOT NULL DEFAULT 0      COMMENT '父评论 ID（0=顶级评论）',
    `tenant_id`   bigint        NOT NULL DEFAULT 0      COMMENT '租户编号',
    `creator`     varchar(64)   NULL     DEFAULT ''     COMMENT '创建者',
    `create_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64)   NULL     DEFAULT ''     COMMENT '更新者',
    `update_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     bit(1)        NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_report_id` (`report_id`)
) ENGINE=InnoDB COMMENT='汇报评论表';


-- =============================================
-- 初始化 6 个默认汇报模板（tenant_id=1 保证 Web 管理端默认租户可见）
-- =============================================

INSERT INTO `bpm_report_template` (`id`, `name`, `type`, `icon`, `description`, `fields`, `default_receiver_ids`, `remind_enabled`, `remind_time`, `status`, `sort`, `tenant_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '日报', 1, 'daily', '每日工作汇报',
 '[{"key":"todayWork","label":"今日完成工作","type":"textarea","required":true,"placeholder":"请输入今日完成的工作内容"},{"key":"unfinishedWork","label":"未完成工作","type":"textarea","required":false,"placeholder":"请输入未完成的工作"},{"key":"needHelp","label":"需要协调事项","type":"textarea","required":false,"placeholder":"请输入需要协调的事项"},{"key":"images","label":"附件图片","type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 1, 1, '1', NOW(), '1', NOW(), b'0'),

(2, '周报', 2, 'weekly', '每周工作汇报',
 '[{"key":"weekSummary","label":"本周工作总结","type":"textarea","required":true,"placeholder":"请输入本周工作总结"},{"key":"nextWeekPlan","label":"下周工作计划","type":"textarea","required":true,"placeholder":"请输入下周工作计划"},{"key":"needHelp","label":"需要协调事项","type":"textarea","required":false,"placeholder":"请输入需要协调的事项"},{"key":"images","label":"附件图片","type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 2, 1, '1', NOW(), '1', NOW(), b'0'),

(3, '月报', 3, 'monthly', '每月工作汇报',
 '[{"key":"monthSummary","label":"本月工作总结","type":"textarea","required":true,"placeholder":"请输入本月工作总结"},{"key":"nextMonthPlan","label":"下月工作计划","type":"textarea","required":true,"placeholder":"请输入下月工作计划"},{"key":"achievement","label":"主要成果","type":"textarea","required":false,"placeholder":"请输入本月主要成果"},{"key":"needHelp","label":"需要协调事项","type":"textarea","required":false,"placeholder":"请输入需要协调的事项"},{"key":"images","label":"附件图片","type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 3, 1, '1', NOW(), '1', NOW(), b'0'),

(4, '自主汇报', 4, 'free', '自由格式汇报',
 '[{"key":"title","label":"汇报主题","type":"text","required":true,"placeholder":"请输入汇报主题"},{"key":"content","label":"汇报内容","type":"textarea","required":true,"placeholder":"请输入汇报内容"},{"key":"images","label":"附件图片","type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 4, 1, '1', NOW(), '1', NOW(), b'0'),

(5, '营业报告', 5, 'business', '营业数据汇报',
 '[{"key":"revenue","label":"营业额","type":"number","required":true,"unit":"元","placeholder":"请输入营业额"},{"key":"cost","label":"成本","type":"number","required":false,"unit":"元","placeholder":"请输入成本"},{"key":"profit","label":"利润","type":"number","required":false,"unit":"元","placeholder":"请输入利润"},{"key":"customerCount","label":"客户数","type":"number","required":false,"unit":"人"},{"key":"summary","label":"经营分析","type":"textarea","required":true,"placeholder":"请输入经营分析"},{"key":"images","label":"附件图片","type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 5, 1, '1', NOW(), '1', NOW(), b'0'),

(6, '销售业绩', 6, 'sales', '销售业绩汇报',
 '[{"key":"salesAmount","label":"销售额","type":"number","required":true,"unit":"元","placeholder":"请输入销售额"},{"key":"orderCount","label":"订单数","type":"number","required":true,"unit":"笔"},{"key":"newCustomers","label":"新增客户","type":"number","required":false,"unit":"个"},{"key":"visitCount","label":"拜访客户数","type":"number","required":false,"unit":"次"},{"key":"summary","label":"工作总结","type":"textarea","required":true,"placeholder":"请输入工作总结"},{"key":"nextPlan","label":"下一步计划","type":"textarea","required":false,"placeholder":"请输入下一步计划"},{"key":"images","label":"附件图片","type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 6, 1, '1', NOW(), '1', NOW(), b'0');

-- 若之前已执行过本脚本（模板 tenant_id 为 0），Web 端仍看不到模板时，可单独执行下面一句，将模板归属到默认租户 1：
-- UPDATE `bpm_report_template` SET `tenant_id` = 1 WHERE `tenant_id` = 0;

-- =============================================
-- 注册定时催报任务到 infra_job
-- =============================================
DELETE FROM `infra_job` WHERE `handler_name` = 'reportRemindJob';
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
    `retry_count`, `retry_interval`, `monitor_timeout`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('汇报催报 Job', 2, 'reportRemindJob', '', '0 0/30 * * * ?',
    1, 0, 0, '1', NOW(), '1', NOW(), b'0');

-- =============================================
-- 初始化汇报管理菜单
-- =============================================
-- 菜单结构：
-- 工作流程 (id=1185)
--   └── 汇报管理 (id=2930, sort=30)  ← 与「流程管理」「审批中心」平级
--       ├── 汇报模板 (id=2931)
--       │   ├── 模板查询 (id=2932)
--       │   ├── 模板创建 (id=2933)
--       │   ├── 模板更新 (id=2934)
--       │   └── 模板删除 (id=2935)
--       ├── 汇报列表 (id=2936)
--       │   └── 汇报查询 (id=2937)
--       └── 汇报统计 (id=2938)
--           └── 统计查询 (id=2939)

-- 二级目录：汇报管理（parent_id=1185，与流程管理/审批中心平级）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2930, '汇报管理', '', 1, 30, 1185, 'report', 'ep:document', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 汇报模板（菜单页面）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2931, '汇报模板', '', 2, 1, 2930, 'template', 'ep:tickets', 'bpm/report/template/index', 'BpmReportTemplate', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 模板按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2932, '模板查询', 'bpm:report-template:query', 3, 1, 2931, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2933, '模板创建', 'bpm:report-template:create', 3, 2, 2931, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2934, '模板更新', 'bpm:report-template:update', 3, 3, 2931, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2935, '模板删除', 'bpm:report-template:delete', 3, 4, 2931, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 汇报列表（菜单页面）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2936, '汇报列表', '', 2, 2, 2930, 'list', 'ep:list', 'bpm/report/index', 'BpmReport', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 汇报列表按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2937, '汇报查询', 'bpm:report:query', 3, 1, 2936, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 汇报统计（菜单页面）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2938, '汇报统计', '', 2, 3, 2930, 'statistics', 'ep:data-analysis', 'bpm/report/statistics/index', 'BpmReportStatistics', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 汇报统计按钮权限（复用 bpm:report:query）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2939, '统计查询', 'bpm:report:query', 3, 1, 2938, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
