package cn.iocoder.yudao.module.aiquotient.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * AiQuotient 错误码枚举类
 *
 * aiquotient 系统，使用 1-041-000-000 段
 */
public interface ErrorCodeConstants {

    // ========== 数据源 1-041-000-000 ==========
    ErrorCode AQ_DATASOURCE_NOT_EXISTS = new ErrorCode(1_041_000_000, "数据源不存在");
    ErrorCode AQ_DATASOURCE_CONNECTION_FAILED = new ErrorCode(1_041_000_001, "数据源连接失败：{}");
    ErrorCode AQ_DATASOURCE_NAME_DUPLICATE = new ErrorCode(1_041_000_002, "已存在同名数据源");
    ErrorCode AQ_DATASOURCE_ACCESS_DENIED = new ErrorCode(1_041_000_003, "无权限访问该数据源");

    // ========== 表/字段 1-041-001-000 ==========
    ErrorCode AQ_TABLE_NOT_EXISTS = new ErrorCode(1_041_001_000, "表不存在");
    ErrorCode AQ_FIELD_NOT_EXISTS = new ErrorCode(1_041_001_001, "字段不存在");

    // ========== 表关系 1-041-002-000 ==========
    ErrorCode AQ_TABLE_RELATION_NOT_EXISTS = new ErrorCode(1_041_002_000, "表关系不存在");

    // ========== 会话 1-041-003-000 ==========
    ErrorCode AQ_CHAT_NOT_EXISTS = new ErrorCode(1_041_003_000, "会话不存在");
    ErrorCode AQ_CHAT_NOT_OWNER = new ErrorCode(1_041_003_001, "该会话不属于当前用户");

    // ========== 问答记录 1-041-004-000 ==========
    ErrorCode AQ_CHAT_RECORD_NOT_EXISTS = new ErrorCode(1_041_004_000, "问答记录不存在");
    ErrorCode AQ_CHAT_RECORD_NOT_FINISHED = new ErrorCode(1_041_004_001, "上次问答尚未完成");

    // ========== 业务术语 1-041-005-000 ==========
    ErrorCode AQ_TERMINOLOGY_NOT_EXISTS = new ErrorCode(1_041_005_000, "业务术语不存在");

    // ========== 训练样例 1-041-006-000 ==========
    ErrorCode AQ_TRAINING_NOT_EXISTS = new ErrorCode(1_041_006_000, "训练样例不存在");

    // ========== 自定义提示词 1-041-007-000 ==========
    ErrorCode AQ_CUSTOM_PROMPT_NOT_EXISTS = new ErrorCode(1_041_007_000, "自定义提示词不存在");

    // ========== 权限规则 1-041-008-000 ==========
    ErrorCode AQ_PERMISSION_NOT_EXISTS = new ErrorCode(1_041_008_000, "权限规则不存在");
    ErrorCode AQ_PERMISSION_FILTER_EXPR_INVALID = new ErrorCode(1_041_008_001, "过滤表达式包含非法关键字，不允许子查询/UNION/注释等危险内容");

    // ========== 嵌入式助手 1-041-009-000 ==========
    ErrorCode AQ_EMBEDDED_NOT_EXISTS = new ErrorCode(1_041_009_000, "嵌入式助手不存在");
    ErrorCode AQ_EMBEDDED_DOMAIN_NOT_ALLOWED = new ErrorCode(1_041_009_001, "当前域名不在白名单中");

    // ========== SQL 引擎 1-041-010-000 ==========
    ErrorCode AQ_SQL_NOT_SELECT = new ErrorCode(1_041_010_000, "只允许执行 SELECT 查询语句");
    ErrorCode AQ_SQL_EXECUTION_FAILED = new ErrorCode(1_041_010_001, "SQL 执行失败：{}");
    ErrorCode AQ_SQL_PARSE_FAILED = new ErrorCode(1_041_010_002, "SQL 解析失败");
    ErrorCode AQ_LLM_RESPONSE_INVALID = new ErrorCode(1_041_010_003, "大模型返回内容无法解析");
    ErrorCode AQ_LLM_CALL_FAILED = new ErrorCode(1_041_010_004, "大模型调用失败：{}");
    ErrorCode AQ_STREAM_ERROR = new ErrorCode(1_041_010_005, "流式输出异常");

    // ========== 仪表板 1-041-011-000 ==========
    ErrorCode AQ_DASHBOARD_NOT_EXISTS = new ErrorCode(1_041_011_000, "仪表板不存在");

    // ========== 变量 1-041-012-000 ==========
    ErrorCode AQ_VARIABLE_NOT_EXISTS = new ErrorCode(1_041_012_000, "变量不存在");
    ErrorCode AQ_VARIABLE_NAME_DUPLICATE = new ErrorCode(1_041_012_001, "变量名已存在");

    // ========== 虚拟视图 1-041-013-000 ==========
    ErrorCode AQ_VIEW_NOT_EXISTS = new ErrorCode(1_041_013_000, "虚拟视图不存在");

}
