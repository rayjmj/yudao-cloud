package cn.iocoder.yudao.module.aiquotient.engine.prompt;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatRecordDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableDO;
import cn.iocoder.yudao.module.aiquotient.engine.dialect.AqDialect;
import cn.iocoder.yudao.module.aiquotient.engine.dialect.AqDialectFactory;
import cn.iocoder.yudao.module.aiquotient.engine.schema.AqMSchemaBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * NL2SQL 多轮 Prompt 组装器
 * <p>
 * 从 classpath 资源目录加载 Prompt 模板文件，根据不同业务场景（SQL 生成、图表配置、
 * 数据分析、推荐问题等）组装多轮对话消息列表，供 LLM 调用使用。
 * </p>
 *
 * <h3>模板占位符约定</h3>
 * <ul>
 *   <li>{@code {limit}} - 查询结果行数上限</li>
 *   <li>{@code {current_time}} - 当前日期时间</li>
 *   <li>{@code {dialect_rules}} - 数据库方言特定规则</li>
 *   <li>{@code {db_engine}} - 数据库引擎类型</li>
 *   <li>{@code {quote_style}} - 字段引用样式</li>
 * </ul>
 *
 * @author AiQuotient
 */
@Component
@Slf4j
public class AqPromptBuilder {

    /** 默认查询结果行数上限 */
    private static final int DEFAULT_LIMIT = 1000;

    /** 日期时间格式化器 */
    private static final DateTimeFormatter DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 需要加载的模板文件名列表（不含扩展名） */
    private static final List<String> TEMPLATE_NAMES = List.of(
            "sql-system", "sql-rules", "sql-process-check",
            "dsl-system", "dsl-rules",
            "chart-system", "chart-rules",
            "analysis-system",
            "predict-system",
            "guess-system",
            "permission-system",
            "datasource-select",
            "table-select"
    );

    /** 模板缓存：key 为模板名称，value 为模板内容 */
    private final Map<String, String> templates = new HashMap<>();

    @Resource
    private AqMSchemaBuilder mSchemaBuilder;

    // ======================== 初始化 ========================

    /**
     * 容器启动后加载所有 Prompt 模板文件到内存
     * <p>
     * 模板文件路径：{@code classpath:prompts/{name}.txt}
     * </p>
     */
    @PostConstruct
    public void init() {
        for (String name : TEMPLATE_NAMES) {
            String path = "prompts/" + name + ".txt";
            try {
                ClassPathResource resource = new ClassPathResource(path);
                if (!resource.exists()) {
                    log.warn("[init] Prompt 模板文件不存在: {}", path);
                    continue;
                }
                try (InputStream is = resource.getInputStream()) {
                    String content = StreamUtils.copyToString(is, StandardCharsets.UTF_8);
                    templates.put(name, content);
                    log.info("[init] 加载 Prompt 模板: {}, 长度={}", name, content.length());
                }
            } catch (IOException e) {
                log.error("[init] 加载 Prompt 模板失败: {}", path, e);
            }
        }
        log.info("[init] 共加载 {} 个 Prompt 模板", templates.size());
    }

    // ======================== SQL 生成 ========================

    /**
     * 构建 SQL 生成的多轮对话消息列表
     * <p>
     * 消息结构依次为：系统规则注入、方言规则确认、流程检查确认、Schema 注入、
     * 可选的业务术语/训练示例/自定义指令，以及历史对话和当前用户问题。
     * </p>
     *
     * @param datasource   目标数据源
     * @param tables       可用表列表（已筛选）
     * @param question     用户当前问题
     * @param history      历史对话记录（按时间正序）
     * @param terminology  业务术语说明，可为空
     * @param training     训练示例，可为空
     * @param customPrompt 自定义附加指令，可为空
     * @return 多轮对话消息列表
     */
    public List<Message> buildSqlGenerationMessages(AqDatasourceDO datasource,
                                                     List<AqTableDO> tables,
                                                     String question,
                                                     List<AqChatRecordDO> history,
                                                     String terminology,
                                                     String training,
                                                     String customPrompt) {
        List<Message> messages = new ArrayList<>();
        AqDialect dialect = AqDialectFactory.getDialect(datasource.getType());

        // 1. SystemMessage: 系统角色设定
        messages.add(new SystemMessage(getTemplate("sql-system")));

        // 2. SQL 规则（含方言规则）
        String dialectRules = combineDialectRules(dialect);
        String rulesContent = getTemplate("sql-rules")
                .replace("{limit}", String.valueOf(DEFAULT_LIMIT))
                .replace("{current_time}", LocalDateTime.now().format(DATETIME_FORMATTER))
                .replace("{dialect_rules}", dialectRules);
        messages.add(new UserMessage(rulesContent));

        // 3. 助手确认理解规则
        messages.add(new AssistantMessage("Understood. I will follow these rules strictly."));

        // 4. SQL 生成流程检查
        String processCheckContent = getTemplate("sql-process-check")
                .replace("{db_engine}", datasource.getType())
                .replace("{quote_style}", dialect.quotePrefix() + dialect.quoteSuffix());
        messages.add(new UserMessage(processCheckContent));

        // 5. 助手确认流程检查
        messages.add(new AssistantMessage("Understood. I will verify each step before finalizing."));

        // 6. M-Schema 注入
        String mSchema = mSchemaBuilder.buildMSchema(datasource, tables);
        messages.add(new UserMessage(mSchema));

        // 7. 助手确认已读 Schema
        messages.add(new AssistantMessage(
                "I have read the schema. I will only use the tables and fields listed above."));

        // 8. 可选：业务术语
        if (isNotBlank(terminology)) {
            messages.add(new UserMessage("【Business Terminology】\n" + terminology));
            messages.add(new AssistantMessage(
                    "Understood. I will apply the business terminology definitions above."));
        }

        // 9. 可选：训练示例
        if (isNotBlank(training)) {
            messages.add(new UserMessage("【Training Examples】\n" + training));
            messages.add(new AssistantMessage(
                    "Understood. I will reference the training examples when generating SQL."));
        }

        // 10. 可选：自定义指令
        if (isNotBlank(customPrompt)) {
            messages.add(new UserMessage("【Additional Instructions】\n" + customPrompt));
            messages.add(new AssistantMessage(
                    "Understood. I will follow the additional instructions provided."));
        }

        // 11. 历史对话记录（交替 User/Assistant）
        if (history != null && !history.isEmpty()) {
            for (AqChatRecordDO record : history) {
                messages.add(new UserMessage(record.getQuestion()));
                // 组装助手历史回复：包含 SQL、图表类型、简要回答
                String assistantReply = buildHistoryAssistantReply(record);
                messages.add(new AssistantMessage(assistantReply));
            }
        }

        // 12. 当前用户问题
        messages.add(new UserMessage(question));

        return messages;
    }

    // ======================== DSL 生成 ========================

    /**
     * 构建 DSL 生成的多轮对话消息列表
     * <p>
     * 与 SQL 生成类似，但 LLM 输出结构化 DSL JSON 而非直接生成 SQL。
     * DSL 方案的 Prompt 更精简：无需方言规则和流程检查步骤。
     * </p>
     *
     * @param datasource   目标数据源
     * @param tables       可用表列表（已筛选）
     * @param question     用户当前问题
     * @param history      历史对话记录（按时间正序）
     * @param terminology  业务术语说明，可为空
     * @param training     训练示例，可为空
     * @param customPrompt 自定义附加指令，可为空
     * @return 多轮对话消息列表
     */
    public List<Message> buildDslGenerationMessages(AqDatasourceDO datasource,
                                                     List<AqTableDO> tables,
                                                     String question,
                                                     List<AqChatRecordDO> history,
                                                     String terminology,
                                                     String training,
                                                     String customPrompt) {
        List<Message> messages = new ArrayList<>();

        // 1. SystemMessage: DSL 系统角色设定
        messages.add(new SystemMessage(getTemplate("dsl-system")));

        // 2. DSL 规则（无需方言规则 — DSL 方言无关！）
        String rulesContent = getTemplate("dsl-rules")
                .replace("{limit}", String.valueOf(DEFAULT_LIMIT))
                .replace("{current_time}", LocalDateTime.now().format(DATETIME_FORMATTER));
        messages.add(new UserMessage(rulesContent));

        // 3. 助手确认理解规则
        messages.add(new AssistantMessage("Understood. I will generate structured DSL JSON following the schema above."));

        // 4. M-Schema 注入（与 SQL 生成完全相同）
        String mSchema = mSchemaBuilder.buildMSchema(datasource, tables);
        messages.add(new UserMessage(mSchema));

        // 5. 助手确认已读 Schema
        messages.add(new AssistantMessage(
                "I have read the schema. I will only reference tables and fields listed above."));

        // 6. 可选：业务术语
        if (isNotBlank(terminology)) {
            messages.add(new UserMessage("【Business Terminology】\n" + terminology));
            messages.add(new AssistantMessage(
                    "Understood. I will apply the business terminology definitions above."));
        }

        // 7. 可选：训练示例
        if (isNotBlank(training)) {
            messages.add(new UserMessage("【Training Examples】\n" + training));
            messages.add(new AssistantMessage(
                    "Understood. I will reference the training examples."));
        }

        // 8. 可选：自定义指令
        if (isNotBlank(customPrompt)) {
            messages.add(new UserMessage("【Additional Instructions】\n" + customPrompt));
            messages.add(new AssistantMessage(
                    "Understood. I will follow the additional instructions provided."));
        }

        // 9. 历史对话记录（交替 User/Assistant）
        if (history != null && !history.isEmpty()) {
            for (AqChatRecordDO record : history) {
                messages.add(new UserMessage(record.getQuestion()));
                String assistantReply = buildHistoryAssistantReply(record);
                messages.add(new AssistantMessage(assistantReply));
            }
        }

        // 10. 当前用户问题
        messages.add(new UserMessage(question));

        return messages;
    }

    /**
     * 构建 DSL 生成消息（紧凑 Schema 版本，表选择+DSL 合一）
     * <p>
     * 与 {@link #buildDslGenerationMessages} 的区别：传入全部表的紧凑 Schema（仅字段名），
     * 让 LLM 在一次调用中同时完成"表选择"和"DSL 生成"。省去独立的表选择 LLM 调用（~7s），
     * 总耗时从 ~16s 降到 ~9-10s。
     * </p>
     *
     * @param datasource    目标数据源
     * @param compactSchema 全部表的紧凑 Schema 文本（由 AqMSchemaBuilder.buildCompactMSchema 生成）
     * @param question      用户当前问题
     * @param history       历史对话记录（按时间正序）
     * @param terminology   业务术语说明，可为空
     * @param training      训练示例，可为空
     * @param customPrompt  自定义附加指令，可为空
     * @return 多轮对话消息列表
     */
    public List<Message> buildDslWithCompactSchemaMessages(AqDatasourceDO datasource,
                                                            String compactSchema,
                                                            String question,
                                                            List<AqChatRecordDO> history,
                                                            String terminology,
                                                            String training,
                                                            String customPrompt) {
        List<Message> messages = new ArrayList<>();

        // 1. SystemMessage: DSL 系统角色设定
        messages.add(new SystemMessage(getTemplate("dsl-system")));

        // 2. DSL 规则
        String rulesContent = getTemplate("dsl-rules")
                .replace("{limit}", String.valueOf(DEFAULT_LIMIT))
                .replace("{current_time}", LocalDateTime.now().format(DATETIME_FORMATTER));
        messages.add(new UserMessage(rulesContent));

        // 3. 助手确认理解规则
        messages.add(new AssistantMessage("Understood. I will generate structured DSL JSON following the schema above."));

        // 4. 紧凑 Schema 注入（全部表，每张表仅一行：表名+注释+字段名列表）
        messages.add(new UserMessage(compactSchema));

        // 5. 助手确认已读 Schema
        messages.add(new AssistantMessage(
                "I have read the schema. I will only reference tables and fields listed above."));

        // 6. 可选：业务术语
        if (isNotBlank(terminology)) {
            messages.add(new UserMessage("【Business Terminology】\n" + terminology));
            messages.add(new AssistantMessage(
                    "Understood. I will apply the business terminology definitions above."));
        }

        // 7. 可选：训练示例
        if (isNotBlank(training)) {
            messages.add(new UserMessage("【Training Examples】\n" + training));
            messages.add(new AssistantMessage(
                    "Understood. I will reference the training examples."));
        }

        // 8. 可选：自定义指令
        if (isNotBlank(customPrompt)) {
            messages.add(new UserMessage("【Additional Instructions】\n" + customPrompt));
            messages.add(new AssistantMessage(
                    "Understood. I will follow the additional instructions provided."));
        }

        // 9. 历史对话记录（交替 User/Assistant）
        if (history != null && !history.isEmpty()) {
            for (AqChatRecordDO record : history) {
                messages.add(new UserMessage(record.getQuestion()));
                String assistantReply = buildHistoryAssistantReply(record);
                messages.add(new AssistantMessage(assistantReply));
            }
        }

        // 10. 当前用户问题
        messages.add(new UserMessage(question));

        return messages;
    }

    // ======================== 图表配置 ========================

    /**
     * 构建图表配置生成的多轮对话消息列表
     *
     * @param question  用户问题
     * @param sql       已生成的 SQL 语句
     * @param columns   查询结果列名列表
     * @param chartType 建议的图表类型
     * @return 多轮对话消息列表
     */
    public List<Message> buildChartConfigMessages(String question, String sql,
                                                   List<String> columns, String chartType) {
        List<Message> messages = new ArrayList<>();

        // 1. SystemMessage: 图表配置系统角色
        messages.add(new SystemMessage(getTemplate("chart-system")));

        // 2. 图表规则
        messages.add(new UserMessage(getTemplate("chart-rules")));

        // 3. 助手确认
        messages.add(new AssistantMessage("Understood. I will generate chart configurations following these rules."));

        // 4. 用户请求
        String userContent = "User question: " + question + "\n"
                + "SQL: " + sql + "\n"
                + "Query result columns: " + String.join(", ", columns) + "\n"
                + "Suggested chart type: " + chartType + "\n\n"
                + "Generate the chart configuration JSON.";
        messages.add(new UserMessage(userContent));

        return messages;
    }

    // ======================== 数据分析 ========================

    /**
     * 构建数据分析的多轮对话消息列表
     *
     * @param question 用户问题
     * @param sql      已执行的 SQL 语句
     * @param dataJson 查询结果的 JSON 字符串
     * @return 多轮对话消息列表
     */
    public List<Message> buildAnalysisMessages(String question, String sql, String dataJson) {
        List<Message> messages = new ArrayList<>();

        // 1. SystemMessage: 数据分析系统角色
        messages.add(new SystemMessage(getTemplate("analysis-system")));

        // 2. 用户请求（包含问题、SQL 和数据）
        String userContent = "User question: " + question + "\n"
                + "SQL: " + sql + "\n"
                + "Query results:\n" + dataJson + "\n\n"
                + "Please provide a data analysis.";
        messages.add(new UserMessage(userContent));

        return messages;
    }

    // ======================== 推荐问题 ========================

    /**
     * 构建推荐问题生成的多轮对话消息列表
     *
     * @param question 用户最近一次提问
     * @param mSchema  数据库 M-Schema 文本
     * @return 多轮对话消息列表
     */
    public List<Message> buildGuessMessages(String question, String mSchema) {
        List<Message> messages = new ArrayList<>();

        // 1. SystemMessage: 推荐问题系统角色
        messages.add(new SystemMessage(getTemplate("guess-system")));

        // 2. 用户请求
        String userContent = "Database schema:\n" + mSchema + "\n\n"
                + "User's recent question: " + question + "\n\n"
                + "Suggest follow-up questions.";
        messages.add(new UserMessage(userContent));

        return messages;
    }

    // ======================== 预测分析 ========================

    /**
     * 构建预测分析的多轮对话消息列表
     *
     * @param question 用户问题
     * @param sql      已执行的 SQL 语句
     * @param dataJson 查询结果的 JSON 字符串（历史数据）
     * @return 多轮对话消息列表
     */
    public List<Message> buildPredictMessages(String question, String sql, String dataJson) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(getTemplate("predict-system")));
        String userContent = "User question: " + question + "\n"
                + "SQL: " + sql + "\n"
                + "Historical data:\n" + dataJson + "\n\n"
                + "Please provide predictions based on this data.";
        messages.add(new UserMessage(userContent));
        return messages;
    }

    // ======================== 权限过滤 ========================

    /**
     * 获取权限过滤模板
     *
     * @return 权限过滤系统提示词内容
     */
    public String getPermissionTemplate() {
        return getTemplate("permission-system");
    }

    // ======================== 表选择 ========================

    /**
     * 构建表选择的多轮对话消息列表
     * <p>
     * 第一阶段 LLM 调用：仅传入表名+注释的精简列表，让 LLM 选出与问题相关的表。
     * Prompt 极短（~5-10K 字符），1-2 秒即可完成。
     * </p>
     *
     * @param question   用户问题
     * @param tableList  格式化的表列表文本（每行一个表：编号. 表名, 注释）
     * @return 多轮对话消息列表
     */
    public List<Message> buildTableSelectMessages(String question, String tableList) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(getTemplate("table-select")));
        String userContent = "Available tables:\n" + tableList + "\n\nUser question: " + question;
        messages.add(new UserMessage(userContent));
        return messages;
    }

    // ======================== 内部方法 ========================

    /**
     * 获取模板内容，模板不存在时返回空字符串并记录警告
     *
     * @param name 模板名称
     * @return 模板内容
     */
    private String getTemplate(String name) {
        String content = templates.get(name);
        if (content == null) {
            log.warn("[getTemplate] 模板不存在: {}", name);
            return "";
        }
        return content;
    }

    /**
     * 合并方言的所有规则说明
     *
     * @param dialect 数据库方言
     * @return 合并后的规则文本
     */
    private String combineDialectRules(AqDialect dialect) {
        StringBuilder sb = new StringBuilder();
        String quotRule = dialect.getQuotRule();
        String limitRule = dialect.getLimitRule();
        String otherRule = dialect.getOtherRule();

        if (isNotBlank(quotRule)) {
            sb.append(quotRule);
        }
        if (isNotBlank(limitRule)) {
            if (!sb.isEmpty()) {
                sb.append("\n");
            }
            sb.append(limitRule);
        }
        if (isNotBlank(otherRule)) {
            if (!sb.isEmpty()) {
                sb.append("\n");
            }
            sb.append(otherRule);
        }
        return sb.toString();
    }

    /**
     * 将历史对话记录的助手回复组装为 JSON 格式字符串
     * <p>
     * 格式：{@code {"sql":"...","chart-type":"...","brief":"..."}}
     * </p>
     *
     * @param record 历史对话记录
     * @return JSON 格式的助手回复
     */
    private String buildHistoryAssistantReply(AqChatRecordDO record) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"sql\":\"").append(escapeJson(record.getSqlText())).append("\"");
        sb.append(",\"chart-type\":\"").append(escapeJson(record.getChartAnswer())).append("\"");
        sb.append(",\"brief\":\"").append(escapeJson(record.getSqlAnswer())).append("\"");
        sb.append("}");
        return sb.toString();
    }

    /**
     * 简单 JSON 字符串转义
     *
     * @param value 原始字符串
     * @return 转义后的字符串
     */
    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * 判断字符串是否非空白
     *
     * @param str 待检查字符串
     * @return 非 null 且非空白时返回 true
     */
    private boolean isNotBlank(String str) {
        return str != null && !str.isBlank();
    }

}
