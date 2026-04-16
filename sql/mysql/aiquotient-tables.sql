-- =====================================================================================
-- AiQuotient 智能问数模块 — 数据库表 DDL
-- 适用数据库：MySQL 5.7+
-- 表前缀：aq_
-- =====================================================================================

-- ============================================
-- 1. 数据源管理
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_datasource` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name`            varchar(128) NOT NULL                COMMENT '数据源名称',
    `description`     varchar(512) NULL     DEFAULT NULL   COMMENT '描述',
    `type`            varchar(32)  NOT NULL                COMMENT '数据库类型: mysql/postgresql/oracle/clickhouse/sqlserver/dm/doris',
    `host`            varchar(256) NOT NULL                COMMENT '主机地址',
    `port`            int          NOT NULL                COMMENT '端口',
    `db_name`         varchar(128) NOT NULL                COMMENT '数据库名',
    `schema_name`     varchar(128) NULL     DEFAULT NULL   COMMENT 'Schema名(PG/Oracle)',
    `username`        varchar(128) NOT NULL                COMMENT '用户名',
    `password`        varchar(512) NOT NULL                COMMENT '密码(加密存储)',
    `extra_params`    varchar(512) NULL     DEFAULT NULL   COMMENT '额外JDBC参数',
    `db_version`      varchar(64)  NULL     DEFAULT NULL   COMMENT '数据库版本(自动探测)',
    `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态: 0=启用 1=禁用',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-数据源';


CREATE TABLE IF NOT EXISTS `aq_table` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `datasource_id`   bigint       NOT NULL                COMMENT '数据源编号',
    `table_name`      varchar(256) NOT NULL                COMMENT '表名',
    `table_comment`   varchar(512) NULL     DEFAULT NULL   COMMENT '原始注释',
    `custom_comment`  varchar(512) NULL     DEFAULT NULL   COMMENT '自定义备注(优先使用)',
    `checked`         bit(1)       NOT NULL DEFAULT b'1'   COMMENT '是否启用',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_datasource_id` (`datasource_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-表';


CREATE TABLE IF NOT EXISTS `aq_field` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `table_id`        bigint       NOT NULL                COMMENT '表编号',
    `datasource_id`   bigint       NOT NULL                COMMENT '数据源编号',
    `field_name`      varchar(256) NOT NULL                COMMENT '字段名',
    `field_type`      varchar(64)  NOT NULL                COMMENT '字段类型',
    `field_comment`   varchar(512) NULL     DEFAULT NULL   COMMENT '原始注释',
    `custom_comment`  varchar(512) NULL     DEFAULT NULL   COMMENT '自定义备注(优先使用)',
    `checked`         bit(1)       NOT NULL DEFAULT b'1'   COMMENT '是否启用(列权限)',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_table_id` (`table_id`) USING BTREE,
    INDEX `idx_datasource_id` (`datasource_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-字段';


CREATE TABLE IF NOT EXISTS `aq_table_relation` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `datasource_id`   bigint       NOT NULL                COMMENT '数据源编号',
    `source_table`    varchar(256) NOT NULL                COMMENT '源表名',
    `source_field`    varchar(256) NOT NULL                COMMENT '源字段名',
    `target_table`    varchar(256) NOT NULL                COMMENT '目标表名',
    `target_field`    varchar(256) NOT NULL                COMMENT '目标字段名',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_datasource_id` (`datasource_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-表关系(外键)';


-- ============================================
-- 2. 聊天会话
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_chat` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id`         bigint       NOT NULL                COMMENT '用户ID',
    `datasource_id`   bigint       NULL     DEFAULT NULL   COMMENT '绑定数据源',
    `model_id`        bigint       NULL     DEFAULT NULL   COMMENT '使用的AI模型ID(关联ai_model表)',
    `title`           varchar(64)  NULL     DEFAULT NULL   COMMENT '会话标题',
    `title_generated` bit(1)       NOT NULL DEFAULT b'0'   COMMENT '标题是否AI生成',
    `origin`          tinyint      NOT NULL DEFAULT 0      COMMENT '来源: 0=页面 1=嵌入式 2=MCP',
    `pinned`          bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否置顶',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-会话';


CREATE TABLE IF NOT EXISTS `aq_chat_record` (
    `id`                      bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `chat_id`                 bigint       NOT NULL                COMMENT '会话编号',
    `user_id`                 bigint       NOT NULL                COMMENT '用户ID',
    `question`                text         NOT NULL                COMMENT '用户问题',
    `sql_answer`              text         NULL                    COMMENT 'LLM原始SQL回复',
    `sql_text`                text         NULL                    COMMENT '提取后的SQL',
    `sql_data`                longtext     NULL                    COMMENT '执行结果JSON',
    `chart_answer`            text         NULL                    COMMENT 'LLM原始图表回复',
    `chart_config`            text         NULL                    COMMENT '解析后的图表配置JSON',
    `analysis`                text         NULL                    COMMENT '数据分析文本',
    `predict`                 text         NULL                    COMMENT '数据预测文本',
    `predict_data`            text         NULL                    COMMENT '预测数据JSON',
    `recommended_questions`   text         NULL                    COMMENT '推荐问题JSON数组',
    `reasoning_content`       text         NULL                    COMMENT '推理思考过程',
    `error_msg`               text         NULL                    COMMENT '错误信息',
    `finished`                bit(1)       NOT NULL DEFAULT b'0'   COMMENT '流水线是否完成',
    `regenerate_from_id`      bigint       NULL     DEFAULT NULL   COMMENT '重新生成来源记录ID',
    `datasource_id`           bigint       NULL     DEFAULT NULL   COMMENT '本次使用的数据源',
    `feedback`                tinyint      NULL     DEFAULT NULL   COMMENT '用户反馈: NULL=未评价 1=点赞 -1=点踩',
    -- 基础字段
    `creator`                 varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`             datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`                 varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`             datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`                 bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`               bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_chat_id` (`chat_id`) USING BTREE,
    INDEX `idx_user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-问答记录';


CREATE TABLE IF NOT EXISTS `aq_chat_log` (
    `id`                 bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `record_id`          bigint       NOT NULL                COMMENT '问答记录编号',
    `chat_id`            bigint       NOT NULL                COMMENT '会话编号',
    `operation`          tinyint      NOT NULL                COMMENT '操作步骤枚举',
    `messages`           longtext     NULL                    COMMENT '消息快照JSON',
    `reasoning_content`  text         NULL                    COMMENT '推理思考过程',
    `input_tokens`       int          NULL     DEFAULT NULL   COMMENT '输入token数',
    `output_tokens`      int          NULL     DEFAULT NULL   COMMENT '输出token数',
    `duration_ms`        bigint       NULL     DEFAULT NULL   COMMENT '耗时(毫秒)',
    `is_local`           bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否本地操作(非LLM)',
    `has_error`          bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否有错误',
    `error_msg`          text         NULL                    COMMENT '错误信息',
    -- 基础字段
    `creator`            varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`            varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`            bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`          bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_record_id` (`record_id`) USING BTREE,
    INDEX `idx_chat_id` (`chat_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-执行日志';


-- ============================================
-- 3. RAG 数据
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_terminology` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `datasource_id`   bigint       NOT NULL                COMMENT '数据源编号',
    `term`            varchar(256) NOT NULL                COMMENT '术语名称',
    `explanation`     text         NOT NULL                COMMENT '术语解释',
    `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态: 0=启用 1=禁用',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_datasource_id` (`datasource_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-业务术语';


CREATE TABLE IF NOT EXISTS `aq_training` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `datasource_id`   bigint       NOT NULL                COMMENT '数据源编号',
    `question`        text         NOT NULL                COMMENT '示例问题',
    `sql_text`        text         NOT NULL                COMMENT '示例SQL',
    `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态: 0=启用 1=禁用',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_datasource_id` (`datasource_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-训练样例';


CREATE TABLE IF NOT EXISTS `aq_custom_prompt` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `datasource_id`   bigint       NOT NULL                COMMENT '数据源编号',
    `name`            varchar(128) NOT NULL                COMMENT '提示词名称',
    `content`         text         NOT NULL                COMMENT '提示词内容',
    `type`            tinyint      NOT NULL DEFAULT 0      COMMENT '类型: 0=SQL生成 1=数据分析 2=数据预测',
    `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态: 0=启用 1=禁用',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_datasource_id` (`datasource_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-自定义提示词';


-- ============================================
-- 4. 权限管理
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_permission` (
    `id`              bigint        NOT NULL AUTO_INCREMENT COMMENT '编号',
    `datasource_id`   bigint        NOT NULL                COMMENT '数据源编号',
    `name`            varchar(128)  NOT NULL                COMMENT '规则名称',
    `type`            tinyint       NOT NULL                COMMENT '类型: 0=行权限 1=列权限',
    `table_name`      varchar(256)  NOT NULL                COMMENT '表名',
    `filter_expr`     text          NULL                    COMMENT '行权限过滤表达式',
    `user_ids`        varchar(1024) NULL     DEFAULT NULL   COMMENT '适用用户ID列表(逗号分隔)',
    `status`          tinyint       NOT NULL DEFAULT 0      COMMENT '状态: 0=启用 1=禁用',
    -- 基础字段
    `creator`         varchar(64)   NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)   NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)        NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint        NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_datasource_id` (`datasource_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-权限规则';


-- ============================================
-- 5. 嵌入式助手
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_embedded_assistant` (
    `id`              bigint        NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name`            varchar(128)  NOT NULL                COMMENT '助手名称',
    `datasource_id`   bigint        NOT NULL                COMMENT '数据源编号',
    `model_id`        bigint        NULL     DEFAULT NULL   COMMENT '绑定模型ID',
    `domains`         varchar(1024) NULL     DEFAULT NULL   COMMENT '允许嵌入的域名(逗号分隔)',
    `welcome_msg`     varchar(512)  NULL     DEFAULT NULL   COMMENT '欢迎语',
    `logo_url`        varchar(512)  NULL     DEFAULT NULL   COMMENT 'Logo URL',
    `theme_color`     varchar(32)   NULL     DEFAULT NULL   COMMENT '主题色',
    `status`          tinyint       NOT NULL DEFAULT 0      COMMENT '状态: 0=启用 1=禁用',
    -- 基础字段
    `creator`         varchar(64)   NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)   NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)        NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint        NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-嵌入式助手';


-- ============================================
-- 6. 仪表板
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_dashboard` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name`            varchar(128) NOT NULL                COMMENT '仪表板名称',
    `description`     varchar(512) NULL     DEFAULT NULL   COMMENT '描述',
    `layout_config`   longtext     NULL                    COMMENT '布局配置JSON(组件位置/大小)',
    `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态: 0=草稿 1=已发布',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-仪表板';


CREATE TABLE IF NOT EXISTS `aq_dashboard_widget` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `dashboard_id`    bigint       NOT NULL                COMMENT '仪表板编号',
    `record_id`       bigint       NULL     DEFAULT NULL   COMMENT '关联的问答记录编号',
    `type`            varchar(32)  NOT NULL DEFAULT 'chart' COMMENT '组件类型: chart/text/tab',
    `title`           varchar(128) NULL     DEFAULT NULL   COMMENT '组件标题',
    `config`          text         NULL                    COMMENT '组件配置JSON',
    `position_x`      int          NOT NULL DEFAULT 0      COMMENT 'X坐标',
    `position_y`      int          NOT NULL DEFAULT 0      COMMENT 'Y坐标',
    `width`           int          NOT NULL DEFAULT 6      COMMENT '宽度(栅格)',
    `height`          int          NOT NULL DEFAULT 4      COMMENT '高度(栅格)',
    `sort`            int          NOT NULL DEFAULT 0      COMMENT '层叠排序',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_dashboard_id` (`dashboard_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-仪表板组件';


-- ============================================
-- 7. 系统配置
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_setting` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `setting_key`     varchar(128) NOT NULL                COMMENT '配置键',
    `setting_value`   text         NOT NULL                COMMENT '配置值',
    `description`     varchar(256) NULL     DEFAULT NULL   COMMENT '配置描述',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_key_tenant` (`setting_key`, `tenant_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-系统配置';

-- 初始化默认配置
INSERT INTO `aq_setting` (`setting_key`, `setting_value`, `description`, `creator`, `updater`)
VALUES
    ('context_rounds', '3', '上下文对话轮数', '1', '1'),
    ('query_limit', '1000', '查询行数限制(LIMIT)', '1', '1'),
    ('query_timeout', '30', '查询超时时间(秒)', '1', '1'),
    ('enable_table_embedding', 'true', '启用表向量选择', '1', '1'),
    ('table_embedding_top_n', '10', '表向量 Top-N', '1', '1'),
    ('enable_reasoning_parse', 'true', '启用推理标签解析', '1', '1');


-- ============================================
-- 8. 变量 API 管理
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_variable` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `datasource_id`   bigint       NULL     DEFAULT NULL   COMMENT '绑定数据源(NULL表示全局)',
    `name`            varchar(128) NOT NULL                COMMENT '变量名',
    `type`            tinyint      NOT NULL DEFAULT 0      COMMENT '类型: 0=静态值 1=API获取',
    `static_value`    varchar(512) NULL     DEFAULT NULL   COMMENT '静态值',
    `api_url`         varchar(512) NULL     DEFAULT NULL   COMMENT 'API URL',
    `api_method`      varchar(16)  NULL     DEFAULT 'GET'  COMMENT 'HTTP方法',
    `api_headers`     text         NULL                    COMMENT '请求头JSON',
    `api_body`        text         NULL                    COMMENT '请求体',
    `value_path`      varchar(256) NULL     DEFAULT NULL   COMMENT '响应取值路径(JSONPath)',
    `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态: 0=启用 1=禁用',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-变量';


-- ============================================
-- 9. 虚拟视图
-- ============================================
CREATE TABLE IF NOT EXISTS `aq_view` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `datasource_id`   bigint       NOT NULL                COMMENT '数据源编号',
    `view_name`       varchar(256) NOT NULL                COMMENT '视图名称',
    `view_comment`    varchar(512) NULL     DEFAULT NULL   COMMENT '视图说明',
    `view_sql`        text         NOT NULL                COMMENT '视图SQL定义',
    `columns`         text         NULL                    COMMENT '列定义JSON: [{"name":"col","type":"varchar","comment":"说明"}]',
    `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态: 0=启用 1=禁用',
    -- 基础字段
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_datasource_id` (`datasource_id`) USING BTREE
) ENGINE=InnoDB COMMENT='智能问数-虚拟视图';
