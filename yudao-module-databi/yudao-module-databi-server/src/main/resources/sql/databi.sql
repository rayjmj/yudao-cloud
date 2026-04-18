-- =============================================
-- DataBI 模块 DDL
-- 共 30 张表，前缀 databi_
-- =============================================

SET NAMES utf8mb4;

-- -------------------------------------------
-- 1. 数据源
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_datasource` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '显示名',
    `type`              VARCHAR(32)  NOT NULL COMMENT '数据源类型：mysql/postgresql/oracle/clickhouse/sqlserver/dm/doris',
    `host`              VARCHAR(256) NOT NULL COMMENT '主机地址',
    `port`              INT          NOT NULL COMMENT '端口',
    `db_name`           VARCHAR(128) NOT NULL COMMENT '数据库名',
    `username`          VARCHAR(128)          DEFAULT NULL COMMENT '用户名',
    `password`          VARCHAR(512)          DEFAULT NULL COMMENT '密码（加密存储）',
    `extra_params`      VARCHAR(512)          DEFAULT NULL COMMENT 'JDBC 额外参数',
    `ssh_enabled`       BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否启用SSH隧道',
    `ssh_host`          VARCHAR(256)          DEFAULT NULL COMMENT 'SSH主机',
    `ssh_port`          INT                   DEFAULT NULL COMMENT 'SSH端口',
    `ssh_username`      VARCHAR(128)          DEFAULT NULL COMMENT 'SSH用户名',
    `ssh_password`      VARCHAR(512)          DEFAULT NULL COMMENT 'SSH密码（加密）',
    `ssh_key`           TEXT                  DEFAULT NULL COMMENT 'SSH私钥',
    `pool_min`          INT                   DEFAULT 1    COMMENT '连接池最小连接数',
    `pool_max`          INT                   DEFAULT 10   COMMENT '连接池最大连接数',
    `status`            TINYINT      NOT NULL DEFAULT 0    COMMENT '状态：0=启用 1=禁用',
    `last_sync_time`    DATETIME              DEFAULT NULL COMMENT '最后同步时间',
    `description`       VARCHAR(512)          DEFAULT NULL COMMENT '描述',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 数据源';

-- -------------------------------------------
-- 2. 表元数据
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_table_meta` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `datasource_id`     BIGINT       NOT NULL COMMENT '数据源ID',
    `table_name`        VARCHAR(256) NOT NULL COMMENT '表名',
    `table_comment`     VARCHAR(512)          DEFAULT NULL COMMENT '表注释',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_datasource_id` (`datasource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 表元数据';

-- -------------------------------------------
-- 3. 字段元数据
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_field_meta` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `datasource_id`     BIGINT       NOT NULL COMMENT '数据源ID',
    `table_meta_id`     BIGINT       NOT NULL COMMENT '表元数据ID',
    `field_name`        VARCHAR(256) NOT NULL COMMENT '字段名',
    `field_type`        VARCHAR(64)  NOT NULL COMMENT '字段类型（原始类型）',
    `field_comment`     VARCHAR(512)          DEFAULT NULL COMMENT '字段注释',
    `is_primary_key`    BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否主键',
    `nullable`          BIT(1)       NOT NULL DEFAULT b'1' COMMENT '是否可空',
    `ordinal_position`  INT                   DEFAULT 0    COMMENT '排序位置',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_table_meta_id` (`table_meta_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 字段元数据';

-- -------------------------------------------
-- 4. 数据集
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_dataset` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '数据集名称',
    `type`              TINYINT      NOT NULL COMMENT '类型：1=SQL 2=Excel 3=API 4=JOIN 5=跨源',
    `datasource_id`     BIGINT                DEFAULT NULL COMMENT '关联数据源ID',
    `sql_content`       TEXT                  DEFAULT NULL COMMENT 'SQL语句',
    `sql_params`        JSON                  DEFAULT NULL COMMENT 'SQL参数定义',
    `join_config`       JSON                  DEFAULT NULL COMMENT '多表关联配置',
    `api_url`           VARCHAR(512)          DEFAULT NULL COMMENT 'API地址',
    `api_method`        VARCHAR(16)           DEFAULT NULL COMMENT 'API方法',
    `api_headers`       JSON                  DEFAULT NULL COMMENT 'API请求头',
    `api_body`          TEXT                  DEFAULT NULL COMMENT 'API请求体',
    `api_data_path`     VARCHAR(256)          DEFAULT NULL COMMENT 'API数据JSONPath',
    `excel_file_url`    VARCHAR(512)          DEFAULT NULL COMMENT 'Excel文件路径',
    `cache_enabled`     BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否启用缓存',
    `cache_refresh_cron` VARCHAR(64)          DEFAULT NULL COMMENT '缓存刷新cron',
    `folder_id`         BIGINT                DEFAULT NULL COMMENT '文件夹ID',
    `status`            TINYINT      NOT NULL DEFAULT 0    COMMENT '状态：0=启用 1=禁用',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_datasource_id` (`datasource_id`),
    INDEX `idx_folder_id` (`folder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 数据集';

-- -------------------------------------------
-- 5. 数据集字段
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_dataset_field` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dataset_id`        BIGINT       NOT NULL COMMENT '数据集ID',
    `origin_name`       VARCHAR(128) NOT NULL COMMENT '原始字段名',
    `alias`             VARCHAR(128)          DEFAULT NULL COMMENT '显示别名',
    `field_type`        VARCHAR(16)  NOT NULL COMMENT '字段类型：STRING/NUMBER/DATE/DATETIME/BOOLEAN',
    `role`              VARCHAR(16)  NOT NULL DEFAULT 'dimension' COMMENT '角色：dimension/metric',
    `is_computed`       BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否计算字段',
    `computed_expr`     VARCHAR(512)          DEFAULT NULL COMMENT '计算表达式',
    `date_format`       VARCHAR(32)           DEFAULT NULL COMMENT '日期格式',
    `ordinal`           INT                   DEFAULT 0    COMMENT '排序',
    `group_config`      JSON                  DEFAULT NULL COMMENT '字段分组配置',
    `desensitize_rule`  VARCHAR(32)           DEFAULT NULL COMMENT '脱敏规则：phone/idcard/email/bankcard/custom',
    `desensitize_start` INT                   DEFAULT NULL COMMENT '自定义脱敏起始位置',
    `desensitize_end`   INT                   DEFAULT NULL COMMENT '自定义脱敏结束位置',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_dataset_id` (`dataset_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 数据集字段';

-- -------------------------------------------
-- 6. 仪表盘（原图表管理已移除，改用 luck-report 报表引擎）
-- -------------------------------------------
-- databi_chart 表已删除，图表功能由 luck-report 替代
-- -------------------------------------------
-- 7. 仪表盘
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_dashboard` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '仪表盘名称',
    `status`            VARCHAR(16)  NOT NULL DEFAULT 'draft' COMMENT '状态：draft/published',
    `published_snapshot` LONGTEXT             DEFAULT NULL COMMENT '已发布的布局快照JSON',
    `layout_config`     JSON                  DEFAULT NULL COMMENT '当前编辑版布局',
    `global_style`      JSON                  DEFAULT NULL COMMENT '全局样式',
    `watermark_enabled` BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否启用水印',
    `watermark_content` VARCHAR(128)          DEFAULT NULL COMMENT '水印文字',
    `external_params`   JSON                  DEFAULT NULL COMMENT '外部参数定义',
    `folder_id`         BIGINT                DEFAULT NULL COMMENT '文件夹ID',
    `cover_url`         VARCHAR(512)          DEFAULT NULL COMMENT '封面图',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_folder_id` (`folder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 仪表盘';

-- -------------------------------------------
-- 8. 仪表盘组件
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_dashboard_widget` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dashboard_id`      BIGINT       NOT NULL COMMENT '仪表盘ID',
    `widget_type`       VARCHAR(32)  NOT NULL COMMENT '组件类型：chart/filter/text/image/tab/video/iframe/decoration',
    `chart_id`          BIGINT                DEFAULT NULL COMMENT '图表组件关联的图表ID',
    `title`             VARCHAR(128)          DEFAULT NULL COMMENT '组件标题',
    `grid_x`            INT          NOT NULL DEFAULT 0    COMMENT '网格X坐标',
    `grid_y`            INT          NOT NULL DEFAULT 0    COMMENT '网格Y坐标',
    `grid_w`            INT          NOT NULL DEFAULT 6    COMMENT '网格宽度',
    `grid_h`            INT          NOT NULL DEFAULT 4    COMMENT '网格高度',
    `config`            JSON                  DEFAULT NULL COMMENT '组件配置',
    `style_config`      JSON                  DEFAULT NULL COMMENT '样式配置',
    `ordinal`           INT                   DEFAULT 0    COMMENT '排序',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_dashboard_id` (`dashboard_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 仪表盘组件';

-- -------------------------------------------
-- 9. 分享链接
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_share_link` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `resource_type`     TINYINT      NOT NULL COMMENT '资源类型：1=数据源 2=数据集 3=图表 4=仪表盘 5=大屏',
    `resource_id`       BIGINT       NOT NULL COMMENT '资源ID',
    `token`             VARCHAR(64)  NOT NULL COMMENT '分享令牌UUID',
    `password`          VARCHAR(32)           DEFAULT NULL COMMENT '访问密码',
    `expire_time`       DATETIME              DEFAULT NULL COMMENT '过期时间',
    `enabled`           BIT(1)       NOT NULL DEFAULT b'1' COMMENT '是否启用',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_token` (`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 分享链接';

-- -------------------------------------------
-- 10. 细粒度权限
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_permission` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `resource_type`     TINYINT      NOT NULL COMMENT '资源类型：1=数据源 2=数据集 3=图表 4=仪表盘 5=大屏',
    `resource_id`       BIGINT       NOT NULL COMMENT '资源ID',
    `grant_type`        VARCHAR(16)  NOT NULL COMMENT '授权类型：user/role/dept',
    `grant_id`          BIGINT       NOT NULL COMMENT '授权对象ID',
    `permission_level`  VARCHAR(16)  NOT NULL DEFAULT 'view' COMMENT '权限级别：view/edit/manage',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_resource` (`resource_type`, `resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 细粒度权限';

-- -------------------------------------------
-- 11. 数据集缓存
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_dataset_cache` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dataset_id`        BIGINT       NOT NULL COMMENT '数据集ID',
    `cache_key`         VARCHAR(64)  NOT NULL COMMENT '缓存键MD5',
    `result_data`       LONGTEXT     NOT NULL COMMENT '缓存的结果数据',
    `row_count`         INT                   DEFAULT 0    COMMENT '行数',
    `expire_time`       DATETIME     NOT NULL COMMENT '过期时间',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_dataset_id` (`dataset_id`),
    INDEX `idx_cache_key` (`cache_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 数据集缓存';

-- -------------------------------------------
-- 12. 文件夹分类
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_folder` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '文件夹名称',
    `parent_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '父文件夹ID（0=根）',
    `resource_type`     TINYINT      NOT NULL COMMENT '资源类型',
    `sort`              INT                   DEFAULT 0    COMMENT '排序',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 文件夹';

-- -------------------------------------------
-- 13. 模板 (v2)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_template` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '模板名称',
    `category`          VARCHAR(64)  NOT NULL COMMENT '分类：dashboard/screen',
    `thumbnail_url`     VARCHAR(512)          DEFAULT NULL COMMENT '缩略图',
    `snapshot_data`     LONGTEXT              DEFAULT NULL COMMENT 'JSON快照',
    `description`       VARCHAR(512)          DEFAULT NULL COMMENT '描述',
    `tags`              VARCHAR(256)          DEFAULT NULL COMMENT '标签',
    `use_count`         INT                   DEFAULT 0    COMMENT '使用次数',
    `is_builtin`        BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否内置模板',
    `status`            TINYINT      NOT NULL DEFAULT 0    COMMENT '状态',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 模板';

-- -------------------------------------------
-- 14. 数据大屏 (v2)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_screen` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '大屏名称',
    `canvas_width`      INT          NOT NULL DEFAULT 1920 COMMENT '画布宽度(px)',
    `canvas_height`     INT          NOT NULL DEFAULT 1080 COMMENT '画布高度(px)',
    `background_config` JSON                  DEFAULT NULL COMMENT '背景配置',
    `global_style`      JSON                  DEFAULT NULL COMMENT '全局样式',
    `status`            VARCHAR(16)  NOT NULL DEFAULT 'draft' COMMENT '状态：draft/published',
    `published_snapshot` LONGTEXT             DEFAULT NULL COMMENT '已发布快照',
    `watermark_enabled` BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否启用水印',
    `external_params`   JSON                  DEFAULT NULL COMMENT '外部参数定义',
    `folder_id`         BIGINT                DEFAULT NULL COMMENT '文件夹ID',
    `cover_url`         VARCHAR(512)          DEFAULT NULL COMMENT '封面图',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_folder_id` (`folder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 数据大屏';

-- -------------------------------------------
-- 15. 大屏组件 (v2)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_screen_component` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `screen_id`         BIGINT       NOT NULL COMMENT '大屏ID',
    `component_type`    VARCHAR(32)  NOT NULL COMMENT '组件类型：chart/filter/text/image/video/iframe/decoration/tab',
    `chart_id`          BIGINT                DEFAULT NULL COMMENT '图表组件关联的图表ID',
    `title`             VARCHAR(128)          DEFAULT NULL COMMENT '组件标题',
    `pos_x`             INT          NOT NULL DEFAULT 0    COMMENT '绝对定位X',
    `pos_y`             INT          NOT NULL DEFAULT 0    COMMENT '绝对定位Y',
    `width`             INT          NOT NULL DEFAULT 400  COMMENT '宽度',
    `height`            INT          NOT NULL DEFAULT 300  COMMENT '高度',
    `rotation`          INT                   DEFAULT 0    COMMENT '旋转角度',
    `z_index`           INT                   DEFAULT 0    COMMENT '图层层级',
    `group_id`          BIGINT                DEFAULT 0    COMMENT '分组ID',
    `locked`            BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否锁定',
    `hidden`            BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否隐藏',
    `config`            JSON                  DEFAULT NULL COMMENT '组件配置',
    `style_config`      JSON                  DEFAULT NULL COMMENT '样式配置',
    `animation_config`  JSON                  DEFAULT NULL COMMENT '动画配置',
    `ordinal`           INT                   DEFAULT 0    COMMENT '排序',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_screen_id` (`screen_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 大屏组件';

-- -------------------------------------------
-- 16. 定时报告 (v2)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_report_schedule` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '报告名称',
    `resource_type`     TINYINT      NOT NULL COMMENT '资源类型：1=仪表盘 2=大屏',
    `resource_id`       BIGINT       NOT NULL COMMENT '资源ID',
    `cron_expr`         VARCHAR(64)  NOT NULL COMMENT '发送周期cron',
    `channel`           VARCHAR(32)  NOT NULL COMMENT '发送渠道：email/dingtalk/wecom/feishu',
    `channel_config`    JSON                  DEFAULT NULL COMMENT '渠道配置',
    `format`            VARCHAR(16)  NOT NULL DEFAULT 'pdf' COMMENT '输出格式：pdf/png',
    `enabled`           BIT(1)       NOT NULL DEFAULT b'1' COMMENT '是否启用',
    `last_send_time`    DATETIME              DEFAULT NULL COMMENT '最后发送时间',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 定时报告';

-- -------------------------------------------
-- 17. 收藏 (v2)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_favorite` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`           BIGINT       NOT NULL COMMENT '用户ID',
    `resource_type`     TINYINT      NOT NULL COMMENT '资源类型',
    `resource_id`       BIGINT       NOT NULL COMMENT '资源ID',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_user_resource` (`user_id`, `resource_type`, `resource_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 收藏';

-- -------------------------------------------
-- 18. 行级权限 (v2)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_row_permission` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dataset_id`        BIGINT       NOT NULL COMMENT '数据集ID',
    `grant_type`        VARCHAR(16)  NOT NULL COMMENT '授权类型：user/role/dept',
    `grant_id`          BIGINT       NOT NULL COMMENT '授权对象ID',
    `filter_rules`      JSON                  DEFAULT NULL COMMENT '行过滤规则',
    `enabled`           BIT(1)       NOT NULL DEFAULT b'1' COMMENT '是否启用',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_dataset_id` (`dataset_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 行级权限';

-- -------------------------------------------
-- 19. 列级权限 (v2)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_column_permission` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dataset_id`        BIGINT       NOT NULL COMMENT '数据集ID',
    `grant_type`        VARCHAR(16)  NOT NULL COMMENT '授权类型：user/role/dept',
    `grant_id`          BIGINT       NOT NULL COMMENT '授权对象ID',
    `allowed_fields`    JSON                  DEFAULT NULL COMMENT '允许查看的字段列表',
    `desensitize_fields` JSON                 DEFAULT NULL COMMENT '需脱敏的字段',
    `enabled`           BIT(1)       NOT NULL DEFAULT b'1' COMMENT '是否启用',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_dataset_id` (`dataset_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 列级权限';

-- -------------------------------------------
-- 20. 内部分享 (v2)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_share_internal` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `resource_type`     TINYINT      NOT NULL COMMENT '资源类型',
    `resource_id`       BIGINT       NOT NULL COMMENT '资源ID',
    `grant_type`        VARCHAR(16)  NOT NULL COMMENT '授权类型：user/role/dept',
    `grant_id`          BIGINT       NOT NULL COMMENT '授权对象ID',
    `permission_level`  VARCHAR(16)  NOT NULL DEFAULT 'view' COMMENT '权限级别：view/edit',
    `expire_time`       DATETIME              DEFAULT NULL COMMENT '过期时间',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_resource` (`resource_type`, `resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 内部分享';

-- -------------------------------------------
-- 21. 填报表单定义 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_entry_form` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '表单名称',
    `datasource_id`     BIGINT       NOT NULL COMMENT '目标数据源ID',
    `target_table`      VARCHAR(128) NOT NULL COMMENT '写入的目标表',
    `form_config`       JSON                  DEFAULT NULL COMMENT '表单字段配置',
    `submit_sql_template` TEXT                DEFAULT NULL COMMENT '提交时执行的SQL模板',
    `description`       VARCHAR(512)          DEFAULT NULL COMMENT '描述',
    `status`            TINYINT      NOT NULL DEFAULT 0    COMMENT '状态：0=草稿 1=已发布',
    `folder_id`         BIGINT                DEFAULT NULL COMMENT '文件夹ID',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 填报表单';

-- -------------------------------------------
-- 22. 填报任务 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_entry_task` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `form_id`           BIGINT       NOT NULL COMMENT '关联表单ID',
    `name`              VARCHAR(128) NOT NULL COMMENT '任务名称',
    `assign_type`       VARCHAR(16)  NOT NULL COMMENT '指派类型：user/role/dept',
    `assign_ids`        VARCHAR(512)          DEFAULT NULL COMMENT '指派对象ID列表',
    `start_time`        DATETIME              DEFAULT NULL COMMENT '任务开始时间',
    `end_time`          DATETIME              DEFAULT NULL COMMENT '截止时间',
    `status`            TINYINT      NOT NULL DEFAULT 0    COMMENT '状态：0=进行中 1=已截止 2=已完成',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_form_id` (`form_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 填报任务';

-- -------------------------------------------
-- 23. 填报记录 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_entry_record` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `task_id`           BIGINT       NOT NULL COMMENT '关联任务ID',
    `form_id`           BIGINT       NOT NULL COMMENT '关联表单ID',
    `submit_data`       JSON                  DEFAULT NULL COMMENT '提交的表单数据',
    `submit_user_id`    BIGINT       NOT NULL COMMENT '提交人ID',
    `submit_time`       DATETIME     NOT NULL COMMENT '提交时间',
    `write_status`      TINYINT      NOT NULL DEFAULT 0    COMMENT '写入状态：0=待写入 1=已写入 2=写入失败',
    `write_message`     VARCHAR(512)          DEFAULT NULL COMMENT '写入结果信息',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_task_id` (`task_id`),
    INDEX `idx_form_id` (`form_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 填报记录';

-- -------------------------------------------
-- 24. 告警规则 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_alert_rule` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '告警名称',
    `dataset_id`        BIGINT       NOT NULL COMMENT '监控的数据集ID',
    `metric_field_id`   BIGINT       NOT NULL COMMENT '监控的指标字段ID',
    `aggregation`       VARCHAR(16)  NOT NULL COMMENT '聚合函数：SUM/AVG/COUNT/MAX/MIN',
    `condition_op`      VARCHAR(16)  NOT NULL COMMENT '条件运算符：gt/lt/gte/lte/eq/ne',
    `threshold`         DECIMAL(20,4) NOT NULL COMMENT '阈值',
    `check_cron`        VARCHAR(64)  NOT NULL COMMENT '检查频率cron',
    `notify_channel`    VARCHAR(32)  NOT NULL COMMENT '通知渠道：email/dingtalk/wecom/feishu/webhook',
    `notify_config`     JSON                  DEFAULT NULL COMMENT '通知配置',
    `cooldown_minutes`  INT                   DEFAULT 60   COMMENT '冷却时间(分钟)',
    `enabled`           BIT(1)       NOT NULL DEFAULT b'1' COMMENT '是否启用',
    `last_trigger_time` DATETIME              DEFAULT NULL COMMENT '最后触发时间',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_dataset_id` (`dataset_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 告警规则';

-- -------------------------------------------
-- 25. 告警日志 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_alert_log` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `rule_id`           BIGINT       NOT NULL COMMENT '告警规则ID',
    `trigger_value`     DECIMAL(20,4)         DEFAULT NULL COMMENT '触发时的实际值',
    `threshold`         DECIMAL(20,4)         DEFAULT NULL COMMENT '触发时的阈值',
    `notify_result`     TINYINT               DEFAULT NULL COMMENT '通知结果：0=成功 1=失败',
    `notify_message`    VARCHAR(512)          DEFAULT NULL COMMENT '通知消息',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_rule_id` (`rule_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 告警日志';

-- -------------------------------------------
-- 26. 外观主题 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_theme` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(64)  NOT NULL COMMENT '主题名称',
    `type`              VARCHAR(16)  NOT NULL DEFAULT 'custom' COMMENT '类型：system/custom',
    `logo_url`          VARCHAR(512)          DEFAULT NULL COMMENT '自定义LOGO',
    `login_bg_url`      VARCHAR(512)          DEFAULT NULL COMMENT '登录背景图',
    `primary_color`     VARCHAR(16)           DEFAULT NULL COMMENT '主色调',
    `nav_style`         VARCHAR(16)           DEFAULT 'light' COMMENT '导航栏风格：light/dark',
    `chart_color_scheme` JSON                 DEFAULT NULL COMMENT '图表默认色系',
    `custom_css`        TEXT                  DEFAULT NULL COMMENT '自定义CSS',
    `is_active`         BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否启用',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 外观主题';

-- -------------------------------------------
-- 27. 自定义字体 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_custom_font` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(64)  NOT NULL COMMENT '字体名称',
    `font_family`       VARCHAR(64)  NOT NULL COMMENT 'CSS font-family名',
    `file_url`          VARCHAR(512) NOT NULL COMMENT '字体文件路径',
    `file_size`         BIGINT                DEFAULT 0    COMMENT '文件大小(bytes)',
    `status`            TINYINT      NOT NULL DEFAULT 0    COMMENT '状态',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 自定义字体';

-- -------------------------------------------
-- 28. 插件注册 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_plugin` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`              VARCHAR(128) NOT NULL COMMENT '插件名称',
    `type`              VARCHAR(32)  NOT NULL COMMENT '类型：datasource/chart/export',
    `class_name`        VARCHAR(256) NOT NULL COMMENT 'SPI实现类全限定名',
    `version`           VARCHAR(32)           DEFAULT NULL COMMENT '版本号',
    `config`            JSON                  DEFAULT NULL COMMENT '插件配置',
    `jar_url`           VARCHAR(512)          DEFAULT NULL COMMENT '插件JAR路径',
    `enabled`           BIT(1)       NOT NULL DEFAULT b'1' COMMENT '是否启用',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 插件';

-- -------------------------------------------
-- 29. 操作审计日志 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_audit_log` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`           BIGINT       NOT NULL COMMENT '操作人ID',
    `user_nickname`     VARCHAR(64)           DEFAULT NULL COMMENT '操作人姓名',
    `resource_type`     VARCHAR(32)  NOT NULL COMMENT '资源类型',
    `resource_id`       BIGINT                DEFAULT NULL COMMENT '资源ID',
    `resource_name`     VARCHAR(128)          DEFAULT NULL COMMENT '资源名称',
    `action`            VARCHAR(32)  NOT NULL COMMENT '操作类型：create/update/delete/publish/share/export/query',
    `detail`            JSON                  DEFAULT NULL COMMENT '操作详情',
    `ip`                VARCHAR(64)           DEFAULT NULL COMMENT 'IP地址',
    `user_agent`        VARCHAR(256)          DEFAULT NULL COMMENT 'User-Agent',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_resource` (`resource_type`, `resource_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 操作审计日志';

-- -------------------------------------------
-- 30. 移动端布局 (v3)
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `databi_mobile_layout` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dashboard_id`      BIGINT       NOT NULL COMMENT '关联仪表盘ID',
    `layout_config`     JSON                  DEFAULT NULL COMMENT '移动端布局配置',
    `enabled`           BIT(1)       NOT NULL DEFAULT b'1' COMMENT '是否启用',
    `creator`           VARCHAR(64)           DEFAULT ''   COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)           DEFAULT ''   COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0    COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_dashboard_id` (`dashboard_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DataBI 移动端布局';
