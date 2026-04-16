package cn.iocoder.yudao.module.aiquotient.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * AiQuotient NL2SQL 流水线操作步骤枚举
 */
@Getter
@AllArgsConstructor
public enum AqOperationEnum {

    SEARCH_TERMINOLOGY(1, "检索业务术语"),
    SEARCH_TRAINING(2, "检索训练样例"),
    SELECT_TABLE(3, "选择相关表"),
    BUILD_SCHEMA(4, "构建 M-Schema"),
    BUILD_PROMPT(5, "组装 Prompt"),
    GENERATE_SQL(6, "生成 SQL"),
    PARSE_SQL(7, "解析 SQL"),
    VALIDATE_SQL(8, "安全检查"),
    INJECT_PERMISSION(9, "注入权限"),
    EXECUTE_SQL(10, "执行 SQL"),
    GENERATE_CHART(11, "生成图表配置"),
    GENERATE_ANALYSIS(12, "生成数据分析"),
    GENERATE_PREDICT(13, "生成数据预测"),
    GENERATE_RECOMMEND(14, "生成推荐问题"),
    ;

    private final int code;
    private final String name;

}
