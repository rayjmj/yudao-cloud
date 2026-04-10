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
    `name_i18n`            varchar(1000) NULL DEFAULT ''        COMMENT '模板名称多语言 JSON',
    `type`                 tinyint      NOT NULL                COMMENT '类型：1=日报 2=周报 3=月报 4=自主汇报 5=营业报告 6=销售业绩',
    `icon`                 varchar(64)  NOT NULL DEFAULT ''     COMMENT '图标标识',
    `description`          varchar(500) NOT NULL DEFAULT ''     COMMENT '模板说明',
    `description_i18n`    varchar(2000) NULL DEFAULT ''        COMMENT '模板说明多语言 JSON',
    `fields`               json         NOT NULL                COMMENT '模板字段定义（JSON 数组，字段可含 labelI18n/placeholderI18n）',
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

-- name_i18n / description_i18n 格式：{"zh":"中文","en":"English","ja":"日本語"}
INSERT INTO `bpm_report_template` (`id`, `name`, `name_i18n`, `type`, `icon`, `description`, `description_i18n`, `fields`, `default_receiver_ids`, `remind_enabled`, `remind_time`, `status`, `sort`, `tenant_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '日报', '{"zh":"日报","en":"Daily Report","ja":"日報"}', 1, 'daily', '每日工作汇报', '{"zh":"每日工作汇报","en":"Daily work report","ja":"毎日の業務報告"}',
 '[{"key":"todayWork","label":"今日完成工作","labelI18n":{"zh":"今日完成工作","en":"Today''s completed work","ja":"本日完了した仕事"},"type":"textarea","required":true,"placeholder":"请输入今日完成的工作内容","placeholderI18n":{"zh":"请输入今日完成的工作内容","en":"Enter today''s completed work","ja":"本日完了した仕事を入力"}},{"key":"unfinishedWork","label":"未完成工作","labelI18n":{"zh":"未完成工作","en":"Unfinished work","ja":"未完了の仕事"},"type":"textarea","required":false,"placeholder":"请输入未完成的工作","placeholderI18n":{"zh":"请输入未完成的工作","en":"Enter unfinished work","ja":"未完了の仕事を入力"}},{"key":"needHelp","label":"需要协调事项","labelI18n":{"zh":"需要协调事项","en":"Items needing coordination","ja":"調整が必要な事項"},"type":"textarea","required":false,"placeholder":"请输入需要协调的事项","placeholderI18n":{"zh":"请输入需要协调的事项","en":"Enter items needing coordination","ja":"調整が必要な事項を入力"}},{"key":"images","label":"附件图片","labelI18n":{"zh":"附件图片","en":"Attachments","ja":"添付画像"},"type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 1, 1, '1', NOW(), '1', NOW(), b'0'),

(2, '周报', '{"zh":"周报","en":"Weekly Report","ja":"週報"}', 2, 'weekly', '每周工作汇报', '{"zh":"每周工作汇报","en":"Weekly work report","ja":"週次業務報告"}',
 '[{"key":"weekSummary","label":"本周工作总结","labelI18n":{"zh":"本周工作总结","en":"This week''s summary","ja":"今週の業務まとめ"},"type":"textarea","required":true,"placeholder":"请输入本周工作总结","placeholderI18n":{"zh":"请输入本周工作总结","en":"Enter this week''s summary","ja":"今週の業務まとめを入力"}},{"key":"nextWeekPlan","label":"下周工作计划","labelI18n":{"zh":"下周工作计划","en":"Next week''s plan","ja":"来週の計画"},"type":"textarea","required":true,"placeholder":"请输入下周工作计划","placeholderI18n":{"zh":"请输入下周工作计划","en":"Enter next week''s plan","ja":"来週の計画を入力"}},{"key":"needHelp","label":"需要协调事项","labelI18n":{"zh":"需要协调事项","en":"Items needing coordination","ja":"調整が必要な事項"},"type":"textarea","required":false,"placeholder":"请输入需要协调的事项","placeholderI18n":{"zh":"请输入需要协调的事项","en":"Enter items needing coordination","ja":"調整が必要な事項を入力"}},{"key":"images","label":"附件图片","labelI18n":{"zh":"附件图片","en":"Attachments","ja":"添付画像"},"type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 2, 1, '1', NOW(), '1', NOW(), b'0'),

(3, '月报', '{"zh":"月报","en":"Monthly Report","ja":"月報"}', 3, 'monthly', '每月工作汇报', '{"zh":"每月工作汇报","en":"Monthly work report","ja":"月次業務報告"}',
 '[{"key":"monthSummary","label":"本月工作总结","labelI18n":{"zh":"本月工作总结","en":"This month''s summary","ja":"今月の業務まとめ"},"type":"textarea","required":true,"placeholder":"请输入本月工作总结","placeholderI18n":{"zh":"请输入本月工作总结","en":"Enter this month''s summary","ja":"今月の業務まとめを入力"}},{"key":"nextMonthPlan","label":"下月工作计划","labelI18n":{"zh":"下月工作计划","en":"Next month''s plan","ja":"来月の計画"},"type":"textarea","required":true,"placeholder":"请输入下月工作计划","placeholderI18n":{"zh":"请输入下月工作计划","en":"Enter next month''s plan","ja":"来月の計画を入力"}},{"key":"achievement","label":"主要成果","labelI18n":{"zh":"主要成果","en":"Key achievements","ja":"主な成果"},"type":"textarea","required":false,"placeholder":"请输入本月主要成果","placeholderI18n":{"zh":"请输入本月主要成果","en":"Enter key achievements","ja":"今月の主な成果を入力"}},{"key":"needHelp","label":"需要协调事项","labelI18n":{"zh":"需要协调事项","en":"Items needing coordination","ja":"調整が必要な事項"},"type":"textarea","required":false,"placeholder":"请输入需要协调的事项","placeholderI18n":{"zh":"请输入需要协调的事项","en":"Enter items needing coordination","ja":"調整が必要な事項を入力"}},{"key":"images","label":"附件图片","labelI18n":{"zh":"附件图片","en":"Attachments","ja":"添付画像"},"type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 3, 1, '1', NOW(), '1', NOW(), b'0'),

(4, '自主汇报', '{"zh":"自主汇报","en":"Free Report","ja":"自由報告"}', 4, 'free', '自由格式汇报', '{"zh":"自由格式汇报","en":"Free format report","ja":"自由形式の報告"}',
 '[{"key":"title","label":"汇报主题","labelI18n":{"zh":"汇报主题","en":"Report title","ja":"報告テーマ"},"type":"text","required":true,"placeholder":"请输入汇报主题","placeholderI18n":{"zh":"请输入汇报主题","en":"Enter report title","ja":"報告テーマを入力"}},{"key":"content","label":"汇报内容","labelI18n":{"zh":"汇报内容","en":"Report content","ja":"報告内容"},"type":"textarea","required":true,"placeholder":"请输入汇报内容","placeholderI18n":{"zh":"请输入汇报内容","en":"Enter report content","ja":"報告内容を入力"}},{"key":"images","label":"附件图片","labelI18n":{"zh":"附件图片","en":"Attachments","ja":"添付画像"},"type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 4, 1, '1', NOW(), '1', NOW(), b'0'),

(5, '营业报告', '{"zh":"营业报告","en":"Business Report","ja":"営業報告"}', 5, 'business', '营业数据汇报', '{"zh":"营业数据汇报","en":"Business data report","ja":"営業データ報告"}',
 '[{"key":"revenue","label":"营业额","labelI18n":{"zh":"营业额","en":"Revenue","ja":"売上高"},"type":"number","required":true,"unit":"元","placeholder":"请输入营业额","placeholderI18n":{"zh":"请输入营业额","en":"Enter revenue","ja":"売上高を入力"}},{"key":"cost","label":"成本","labelI18n":{"zh":"成本","en":"Cost","ja":"コスト"},"type":"number","required":false,"unit":"元","placeholder":"请输入成本","placeholderI18n":{"zh":"请输入成本","en":"Enter cost","ja":"コストを入力"}},{"key":"profit","label":"利润","labelI18n":{"zh":"利润","en":"Profit","ja":"利益"},"type":"number","required":false,"unit":"元","placeholder":"请输入利润","placeholderI18n":{"zh":"请输入利润","en":"Enter profit","ja":"利益を入力"}},{"key":"customerCount","label":"客户数","labelI18n":{"zh":"客户数","en":"Customer count","ja":"顧客数"},"type":"number","required":false,"unit":"人"},{"key":"summary","label":"经营分析","labelI18n":{"zh":"经营分析","en":"Business analysis","ja":"経営分析"},"type":"textarea","required":true,"placeholder":"请输入经营分析","placeholderI18n":{"zh":"请输入经营分析","en":"Enter business analysis","ja":"経営分析を入力"}},{"key":"images","label":"附件图片","labelI18n":{"zh":"附件图片","en":"Attachments","ja":"添付画像"},"type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 5, 1, '1', NOW(), '1', NOW(), b'0'),

(6, '销售业绩', '{"zh":"销售业绩","en":"Sales Performance","ja":"銷售業績"}', 6, 'sales', '销售业绩汇报', '{"zh":"销售业绩汇报","en":"Sales performance report","ja":"銷售業績報告"}',
 '[{"key":"salesAmount","label":"销售额","labelI18n":{"zh":"销售额","en":"Sales amount","ja":"売上額"},"type":"number","required":true,"unit":"元","placeholder":"请输入销售额","placeholderI18n":{"zh":"请输入销售额","en":"Enter sales amount","ja":"売上額を入力"}},{"key":"orderCount","label":"订单数","labelI18n":{"zh":"订单数","en":"Order count","ja":"注文数"},"type":"number","required":true,"unit":"笔"},{"key":"newCustomers","label":"新增客户","labelI18n":{"zh":"新增客户","en":"New customers","ja":"新規顧客"},"type":"number","required":false,"unit":"个"},{"key":"visitCount","label":"拜访客户数","labelI18n":{"zh":"拜访客户数","en":"Customer visits","ja":"訪問顧客数"},"type":"number","required":false,"unit":"次"},{"key":"summary","label":"工作总结","labelI18n":{"zh":"工作总结","en":"Work summary","ja":"業務まとめ"},"type":"textarea","required":true,"placeholder":"请输入工作总结","placeholderI18n":{"zh":"请输入工作总结","en":"Enter work summary","ja":"業務まとめを入力"}},{"key":"nextPlan","label":"下一步计划","labelI18n":{"zh":"下一步计划","en":"Next steps","ja":"次の計画"},"type":"textarea","required":false,"placeholder":"请输入下一步计划","placeholderI18n":{"zh":"请输入下一步计划","en":"Enter next steps","ja":"次の計画を入力"}},{"key":"images","label":"附件图片","labelI18n":{"zh":"附件图片","en":"Attachments","ja":"添付画像"},"type":"images","required":false,"maxCount":9}]',
 '[]', b'0', '', 0, 6, 1, '1', NOW(), '1', NOW(), b'0');

-- 若之前已执行过本脚本（模板 tenant_id 为 0），Web 端仍看不到模板时，可单独执行下面一句，将模板归属到默认租户 1：
-- UPDATE `bpm_report_template` SET `tenant_id` = 1 WHERE `tenant_id` = 0;

-- 若已有库未含多语言字段，可执行以下 ALTER 升级：
-- ALTER TABLE `bpm_report_template` ADD COLUMN `name_i18n` varchar(1000) NULL DEFAULT '' COMMENT '模板名称多语言 JSON' AFTER `name`;
-- ALTER TABLE `bpm_report_template` ADD COLUMN `description_i18n` varchar(2000) NULL DEFAULT '' COMMENT '模板说明多语言 JSON' AFTER `description`;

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
-- SHR（path=/hr）
--   └── 汇报管理 (id=2930, sort=30)
--       ├── 汇报模板 (id=2931)
--       │   ├── 模板查询 (id=2932)
--       │   ├── 模板创建 (id=2933)
--       │   ├── 模板更新 (id=2934)
--       │   └── 模板删除 (id=2935)
--       ├── 汇报列表 (id=2936)
--       │   └── 汇报查询 (id=2937)
--       └── 汇报统计 (id=2938)
--           └── 统计查询 (id=2939)
-- 依赖：已存在 SHR 一级菜单（path='/hr'）

SET @shr_root_id = (SELECT id FROM system_menu WHERE path = '/hr' AND parent_id = 0 AND deleted = 0 LIMIT 1);

-- 二级目录：汇报管理（挂在 SHR 下）
-- 使用 ON DUPLICATE KEY UPDATE 避免重复执行脚本时报主键冲突
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2930, '汇报管理', '', 1, 30, @shr_root_id, 'report', 'ep:document', NULL, NULL, 0, b'1', b'1', b'1', 'sys.menu.reportManager', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `path` = VALUES(`path`), `icon` = VALUES(`icon`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2931, '汇报模板', '', 2, 1, 2930, 'template', 'ep:tickets', 'bpm/report/template/index', 'BpmReportTemplate', 0, b'1', b'1', b'1', 'sys.menu.reportTemplate', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `path` = VALUES(`path`), `icon` = VALUES(`icon`), `component` = VALUES(`component`), `component_name` = VALUES(`component_name`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2932, '模板查询', 'bpm:report-template:query', 3, 1, 2931, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `permission` = VALUES(`permission`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2933, '模板创建', 'bpm:report-template:create', 3, 2, 2931, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `permission` = VALUES(`permission`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2934, '模板更新', 'bpm:report-template:update', 3, 3, 2931, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `permission` = VALUES(`permission`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2935, '模板删除', 'bpm:report-template:delete', 3, 4, 2931, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `permission` = VALUES(`permission`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2936, '汇报列表', '', 2, 2, 2930, 'list', 'ep:list', 'bpm/report/index', 'BpmReport', 0, b'1', b'1', b'1', 'sys.menu.reportList', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `path` = VALUES(`path`), `icon` = VALUES(`icon`), `component` = VALUES(`component`), `component_name` = VALUES(`component_name`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2937, '汇报查询', 'bpm:report:query', 3, 1, 2936, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `permission` = VALUES(`permission`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2938, '汇报统计', '', 2, 3, 2930, 'statistics', 'ep:data-analysis', 'bpm/report/statistics/index', 'BpmReportStatistics', 0, b'1', b'1', b'1', 'sys.menu.reportStatistics', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `path` = VALUES(`path`), `icon` = VALUES(`icon`), `component` = VALUES(`component`), `component_name` = VALUES(`component_name`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2939, '统计查询', 'bpm:report:query', 3, 1, 2938, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `permission` = VALUES(`permission`), `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);
