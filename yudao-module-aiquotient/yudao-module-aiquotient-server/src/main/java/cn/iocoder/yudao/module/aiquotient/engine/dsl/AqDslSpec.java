package cn.iocoder.yudao.module.aiquotient.engine.dsl;

import lombok.Data;

import java.util.List;

/**
 * NL2DSL 领域特定语言规范
 * <p>
 * LLM 生成此结构化 JSON 而非直接生成 SQL，由 {@link AqDslCompiler} 确定性编译为 SQL。
 * 相比直接生成 SQL，DSL 方案有以下优势：
 * <ul>
 *   <li>输出 token 减少约 50-60%，降低 LLM 延迟</li>
 *   <li>约束输出空间（~10 个操作符 vs 完整 SQL 语法），提高准确率</li>
 *   <li>方言无关：LLM 不需要知道目标数据库方言</li>
 *   <li>安全性天然保障：结构化 DSL 无法注入 SQL</li>
 * </ul>
 * </p>
 *
 * @author AiQuotient
 */
@Data
public class AqDslSpec {

    // ======================== 状态 ========================

    /** 是否成功生成 DSL（false 表示 LLM 判断无法处理） */
    private boolean success = true;

    /** 失败时的错误说明 */
    private String error;

    // ======================== 澄清模式 ========================

    /** 澄清选项（mode=clarify 时使用），AI 判断问题模糊时返回 */
    private ClarifySpec clarify;

    @Data
    public static class ClarifySpec {
        /** 向用户提出的澄清问题 */
        private String question;
        /** 供用户选择的选项列表（2-4个） */
        private List<String> options;
    }

    // ======================== 数据源 ========================

    /** 主表名 */
    private String source;

    /** JOIN 定义列表 */
    private List<JoinSpec> joins;

    // ======================== 查询模式 ========================

    /**
     * 查询模式：
     * <ul>
     *   <li>{@code aggregate} — 聚合查询（dimensions + measures → GROUP BY）</li>
     *   <li>{@code detail} — 明细查询（detailFields → SELECT fields）</li>
     *   <li>{@code count_only} — 仅计数（→ SELECT COUNT(*)）</li>
     * </ul>
     */
    private String mode;

    // ======================== 聚合模式字段 ========================

    /** 维度字段（GROUP BY 列），支持原始字段名或表达式 */
    private List<String> dimensions;

    /** 度量（聚合）字段列表 */
    private List<MeasureSpec> measures;

    /** HAVING 过滤条件（作用于聚合后的结果） */
    private List<FilterSpec> having;

    // ======================== 明细模式字段 ========================

    /** 明细查询的输出字段列表 */
    private List<String> detailFields;

    // ======================== 通用字段 ========================

    /** WHERE 过滤条件 */
    private List<FilterSpec> filters;

    /** 排序规则 */
    private List<SortSpec> sort;

    /** 返回行数上限 */
    private Integer limit;

    // ======================== 展示相关 ========================

    /** 建议图表类型：table / column / bar / line / pie */
    private String chartType;

    /** 查询结果的简要描述标题（与用户问题同语言） */
    private String brief;

    // ======================== 内嵌类型 ========================

    /**
     * JOIN 定义
     */
    @Data
    public static class JoinSpec {
        /** 要 JOIN 的表名 */
        private String table;
        /** 左侧字段（含表名前缀，如 orders.user_id） */
        private String leftField;
        /** 右侧字段（含表名前缀，如 users.id） */
        private String rightField;
        /** JOIN 类型：INNER / LEFT / RIGHT（默认 LEFT） */
        private String type;
    }

    /**
     * 度量（聚合）定义
     */
    @Data
    public static class MeasureSpec {
        /** 原始字段名（含表名前缀，如 orders.amount） */
        private String field;
        /** 聚合函数：SUM / COUNT / AVG / MAX / MIN / COUNT_DISTINCT */
        private String agg;
        /** 输出别名 */
        private String alias;
    }

    /**
     * 过滤条件定义
     */
    @Data
    public static class FilterSpec {
        /** 字段名（含表名前缀） */
        private String field;
        /**
         * 操作符：
         * = / != / > / >= / < / <= /
         * IN / NOT_IN / LIKE / NOT_LIKE /
         * IS_NULL / IS_NOT_NULL / BETWEEN
         */
        private String op;
        /**
         * 过滤值。
         * <ul>
         *   <li>单值：字符串或数字</li>
         *   <li>IN/NOT_IN：JSON 数组 ["a","b","c"]</li>
         *   <li>BETWEEN：JSON 数组 [lower, upper]</li>
         *   <li>IS_NULL/IS_NOT_NULL：忽略此字段</li>
         * </ul>
         */
        private Object value;
    }

    /**
     * 排序定义
     */
    @Data
    public static class SortSpec {
        /** 字段名或别名 */
        private String field;
        /** 排序方向：ASC / DESC（默认 ASC） */
        private String order;
    }

}
