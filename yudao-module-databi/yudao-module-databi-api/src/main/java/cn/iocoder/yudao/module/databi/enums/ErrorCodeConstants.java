package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * DataBI 模块错误码枚举类
 *
 * databi 系统，使用 1-042-000-000 段
 */
public interface ErrorCodeConstants {

    // ========== 数据源 1-042-001-000 ==========
    ErrorCode DATASOURCE_NOT_EXISTS = new ErrorCode(1_042_001_000, "数据源不存在");
    ErrorCode DATASOURCE_CONNECTION_FAILED = new ErrorCode(1_042_001_001, "数据源连接测试失败");
    ErrorCode DATASOURCE_NAME_DUPLICATE = new ErrorCode(1_042_001_002, "数据源名称已存在");
    ErrorCode DATASOURCE_IN_USE = new ErrorCode(1_042_001_003, "数据源正被数据集引用，无法删除");
    ErrorCode DATASOURCE_SYNC_FAILED = new ErrorCode(1_042_001_004, "同步表结构失败");
    ErrorCode DATASOURCE_TYPE_NOT_SUPPORTED = new ErrorCode(1_042_001_005, "不支持的数据源类型");
    ErrorCode DATASOURCE_SSH_TUNNEL_FAILED = new ErrorCode(1_042_001_006, "SSH 隧道连接失败");

    // ========== 数据集 1-042-002-000 ==========
    ErrorCode DATASET_NOT_EXISTS = new ErrorCode(1_042_002_000, "数据集不存在");
    ErrorCode DATASET_NAME_DUPLICATE = new ErrorCode(1_042_002_001, "数据集名称已存在");
    ErrorCode DATASET_SQL_INVALID = new ErrorCode(1_042_002_002, "SQL 语句不合法");
    ErrorCode DATASET_SQL_DANGEROUS = new ErrorCode(1_042_002_003, "SQL 语句包含危险操作（INSERT/UPDATE/DELETE/DROP等）");
    ErrorCode DATASET_EXCEL_PARSE_FAILED = new ErrorCode(1_042_002_004, "Excel 文件解析失败");
    ErrorCode DATASET_API_FETCH_FAILED = new ErrorCode(1_042_002_005, "API 数据源请求失败");
    ErrorCode DATASET_IN_USE = new ErrorCode(1_042_002_006, "数据集正被图表引用，无法删除");
    ErrorCode DATASET_FIELD_NOT_EXISTS = new ErrorCode(1_042_002_007, "数据集字段不存在");
    ErrorCode DATASET_JOIN_CONFIG_INVALID = new ErrorCode(1_042_002_008, "多表关联配置不合法");
    ErrorCode DATASET_PARAM_MISSING = new ErrorCode(1_042_002_009, "SQL 参数缺失");
    ErrorCode DATASET_CROSS_SOURCE_FAILED = new ErrorCode(1_042_002_010, "跨源数据集查询失败");
    ErrorCode DATASET_PREVIEW_FAILED = new ErrorCode(1_042_002_011, "数据预览失败");
    ErrorCode DATASET_CACHE_EXPIRED = new ErrorCode(1_042_002_012, "数据集缓存已过期");

    // ========== 图表 1-042-003-000 ==========
    ErrorCode CHART_NOT_EXISTS = new ErrorCode(1_042_003_000, "图表不存在");
    ErrorCode CHART_NAME_DUPLICATE = new ErrorCode(1_042_003_001, "图表名称已存在");
    ErrorCode CHART_TYPE_NOT_SUPPORTED = new ErrorCode(1_042_003_002, "不支持的图表类型");
    ErrorCode CHART_QUERY_FAILED = new ErrorCode(1_042_003_003, "图表数据查询失败");
    ErrorCode CHART_IN_USE = new ErrorCode(1_042_003_004, "图表正被仪表盘/大屏引用，无法删除");
    ErrorCode CHART_CONFIG_INVALID = new ErrorCode(1_042_003_005, "图表配置不合法");

    // ========== 仪表盘 1-042-004-000 ==========
    ErrorCode DASHBOARD_NOT_EXISTS = new ErrorCode(1_042_004_000, "仪表盘不存在");
    ErrorCode DASHBOARD_NAME_DUPLICATE = new ErrorCode(1_042_004_001, "仪表盘名称已存在");
    ErrorCode DASHBOARD_NOT_PUBLISHED = new ErrorCode(1_042_004_002, "仪表盘尚未发布");
    ErrorCode DASHBOARD_REVERT_NO_SNAPSHOT = new ErrorCode(1_042_004_003, "无已发布快照可供回滚");

    // ========== 数据大屏 1-042-005-000 ==========
    ErrorCode SCREEN_NOT_EXISTS = new ErrorCode(1_042_005_000, "数据大屏不存在");
    ErrorCode SCREEN_NAME_DUPLICATE = new ErrorCode(1_042_005_001, "数据大屏名称已存在");
    ErrorCode SCREEN_NOT_PUBLISHED = new ErrorCode(1_042_005_002, "数据大屏尚未发布");
    ErrorCode SCREEN_REVERT_NO_SNAPSHOT = new ErrorCode(1_042_005_003, "无已发布快照可供回滚");

    // ========== 模板 1-042-006-000 ==========
    ErrorCode TEMPLATE_NOT_EXISTS = new ErrorCode(1_042_006_000, "模板不存在");
    ErrorCode TEMPLATE_SNAPSHOT_INVALID = new ErrorCode(1_042_006_001, "模板快照数据不合法");
    ErrorCode TEMPLATE_APPLY_FAILED = new ErrorCode(1_042_006_002, "模板应用失败");
    ErrorCode TEMPLATE_EXPORT_FAILED = new ErrorCode(1_042_006_003, "模板导出失败");

    // ========== 分享 1-042-007-000 ==========
    ErrorCode SHARE_LINK_NOT_EXISTS = new ErrorCode(1_042_007_000, "分享链接不存在");
    ErrorCode SHARE_LINK_EXPIRED = new ErrorCode(1_042_007_001, "分享链接已过期");
    ErrorCode SHARE_LINK_PASSWORD_WRONG = new ErrorCode(1_042_007_002, "分享链接密码错误");
    ErrorCode SHARE_LINK_DISABLED = new ErrorCode(1_042_007_003, "分享链接已禁用");
    ErrorCode SHARE_INTERNAL_NOT_EXISTS = new ErrorCode(1_042_007_004, "内部分享记录不存在");

    // ========== 权限 1-042-008-000 ==========
    ErrorCode PERMISSION_NOT_EXISTS = new ErrorCode(1_042_008_000, "权限记录不存在");
    ErrorCode PERMISSION_DENIED = new ErrorCode(1_042_008_001, "无权访问该资源");
    ErrorCode ROW_PERMISSION_NOT_EXISTS = new ErrorCode(1_042_008_002, "行权限记录不存在");
    ErrorCode COLUMN_PERMISSION_NOT_EXISTS = new ErrorCode(1_042_008_003, "列权限记录不存在");

    // ========== 文件夹 1-042-009-000 ==========
    ErrorCode FOLDER_NOT_EXISTS = new ErrorCode(1_042_009_000, "文件夹不存在");
    ErrorCode FOLDER_NAME_DUPLICATE = new ErrorCode(1_042_009_001, "同级目录下文件夹名称已存在");
    ErrorCode FOLDER_NOT_EMPTY = new ErrorCode(1_042_009_002, "文件夹非空，无法删除");

    // ========== 收藏 1-042-010-000 ==========
    ErrorCode FAVORITE_ALREADY_EXISTS = new ErrorCode(1_042_010_000, "已收藏该资源");
    ErrorCode FAVORITE_NOT_EXISTS = new ErrorCode(1_042_010_001, "收藏记录不存在");

    // ========== 定时报告 1-042-011-000 ==========
    ErrorCode REPORT_SCHEDULE_NOT_EXISTS = new ErrorCode(1_042_011_000, "定时报告不存在");
    ErrorCode REPORT_SCREENSHOT_FAILED = new ErrorCode(1_042_011_001, "报告截图生成失败");
    ErrorCode REPORT_SEND_FAILED = new ErrorCode(1_042_011_002, "报告发送失败");

    // ========== 数据填报 1-042-012-000 ==========
    ErrorCode ENTRY_FORM_NOT_EXISTS = new ErrorCode(1_042_012_000, "填报表单不存在");
    ErrorCode ENTRY_FORM_NOT_PUBLISHED = new ErrorCode(1_042_012_001, "填报表单尚未发布");
    ErrorCode ENTRY_TASK_NOT_EXISTS = new ErrorCode(1_042_012_002, "填报任务不存在");
    ErrorCode ENTRY_TASK_EXPIRED = new ErrorCode(1_042_012_003, "填报任务已截止");
    ErrorCode ENTRY_SUBMIT_FAILED = new ErrorCode(1_042_012_004, "填报数据提交失败");
    ErrorCode ENTRY_WRITE_BACK_FAILED = new ErrorCode(1_042_012_005, "填报数据写回目标表失败");
    ErrorCode ENTRY_SQL_DANGEROUS = new ErrorCode(1_042_012_006, "填报 SQL 模板包含危险操作");

    // ========== 告警 1-042-013-000 ==========
    ErrorCode ALERT_RULE_NOT_EXISTS = new ErrorCode(1_042_013_000, "告警规则不存在");
    ErrorCode ALERT_CHECK_FAILED = new ErrorCode(1_042_013_001, "告警指标检查失败");
    ErrorCode ALERT_NOTIFY_FAILED = new ErrorCode(1_042_013_002, "告警通知发送失败");

    // ========== 外观主题 1-042-014-000 ==========
    ErrorCode THEME_NOT_EXISTS = new ErrorCode(1_042_014_000, "主题不存在");
    ErrorCode THEME_NAME_DUPLICATE = new ErrorCode(1_042_014_001, "主题名称已存在");

    // ========== 字体管理 1-042-015-000 ==========
    ErrorCode FONT_NOT_EXISTS = new ErrorCode(1_042_015_000, "字体不存在");
    ErrorCode FONT_FILE_INVALID = new ErrorCode(1_042_015_001, "字体文件格式不合法");
    ErrorCode FONT_NAME_DUPLICATE = new ErrorCode(1_042_015_002, "字体名称已存在");

    // ========== 插件 1-042-016-000 ==========
    ErrorCode PLUGIN_NOT_EXISTS = new ErrorCode(1_042_016_000, "插件不存在");
    ErrorCode PLUGIN_LOAD_FAILED = new ErrorCode(1_042_016_001, "插件加载失败");
    ErrorCode PLUGIN_CLASS_NOT_FOUND = new ErrorCode(1_042_016_002, "插件 SPI 实现类未找到");

    // ========== 审计日志 1-042-017-000 ==========
    ErrorCode AUDIT_LOG_EXPORT_FAILED = new ErrorCode(1_042_017_000, "审计日志导出失败");

    // ========== 血缘分析 1-042-018-000 ==========
    ErrorCode LINEAGE_RESOURCE_NOT_EXISTS = new ErrorCode(1_042_018_000, "血缘追溯的资源不存在");

    // ========== 移动端布局 1-042-019-000 ==========
    ErrorCode MOBILE_LAYOUT_NOT_EXISTS = new ErrorCode(1_042_019_000, "移动端布局不存在");

}
