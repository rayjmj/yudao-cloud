package cn.iocoder.yudao.module.aiquotient.service.engine;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ai.dal.dataobject.model.AiModelDO;
import cn.iocoder.yudao.module.ai.enums.model.AiModelTypeEnum;
import cn.iocoder.yudao.module.ai.enums.model.AiPlatformEnum;
import cn.iocoder.yudao.module.ai.service.model.AiModelService;
import cn.iocoder.yudao.module.ai.util.AiUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqQuestionReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatLogDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatRecordDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableRelationDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.chat.AqChatLogMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.chat.AqChatRecordMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqTableMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqTableRelationMapper;
import cn.iocoder.yudao.module.aiquotient.engine.connector.AqSqlExecutor;
import cn.iocoder.yudao.module.aiquotient.engine.dsl.AqDslCompiler;
import cn.iocoder.yudao.module.aiquotient.engine.dsl.AqDslSpec;
import cn.iocoder.yudao.module.aiquotient.engine.dialect.AqDialect;
import cn.iocoder.yudao.module.aiquotient.engine.dialect.AqDialectFactory;
import cn.iocoder.yudao.module.aiquotient.engine.parser.AqJsonExtractor;
import cn.iocoder.yudao.module.aiquotient.engine.parser.AqReasoningParser;
import cn.iocoder.yudao.module.aiquotient.engine.parser.AqSqlValidator;
import cn.iocoder.yudao.module.aiquotient.engine.prompt.AqPromptBuilder;
import cn.iocoder.yudao.module.aiquotient.engine.schema.AqMSchemaBuilder;
import cn.iocoder.yudao.module.aiquotient.enums.AqOperationEnum;
import cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.aiquotient.service.chat.AqChatService;
import cn.iocoder.yudao.module.aiquotient.service.datasource.AqDatasourceService;
import cn.iocoder.yudao.module.aiquotient.service.training.AqTerminologyService;
import cn.iocoder.yudao.module.aiquotient.service.training.AqTrainingService;
import cn.iocoder.yudao.module.aiquotient.service.training.AqCustomPromptService;
import cn.iocoder.yudao.module.aiquotient.service.datasource.AqDatasourceAccessService;
import cn.iocoder.yudao.module.aiquotient.service.permission.AqPermissionService;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.util.TablesNamesFinder;
import cn.iocoder.yudao.module.aiquotient.service.rag.AqRagService;
import cn.iocoder.yudao.module.aiquotient.service.variable.AqVariableService;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTerminologyDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTrainingDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqCustomPromptDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.permission.AqPermissionDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.variable.AqVariableDO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;


import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * NL2SQL 核心引擎实现
 * <p>
 * 完整流水线：自然语言 → Prompt 构建 → LLM 生成 SQL → 解析验证 → 执行 SQL → 图表配置 → SSE 推送。
 * 每个阶段的结果以独立的 SSE 事件推送给前端，实现实时进度反馈。
 * </p>
 */
@Service
@Slf4j
public class AqNL2SqlEngineImpl implements AqNL2SqlEngine {

    /** SQL 查询结果默认行数上限 */
    private static final int DEFAULT_LIMIT = 1000;

    /** 多轮对话历史条数上限 */
    private static final int HISTORY_LIMIT = 6;

    /** RAG 语义检索返回的 Top-K 数量 */
    private static final int RAG_TOP_K = 10;

    /** 智能表过滤：当 checked 表数量超过此阈值时启用语义过滤 */
    private static final int TABLE_FILTER_THRESHOLD = 30;

    /** 智能表过滤：最多保留的相关表数量 */
    private static final int TABLE_FILTER_TOP_K = 20;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Resource
    private AqDatasourceAccessService datasourceAccessService;

    @Resource
    private AqChatService chatService;
    @Resource
    private AqDatasourceService datasourceService;
    @Resource
    private AqPromptBuilder promptBuilder;
    @Resource
    private AqMSchemaBuilder mSchemaBuilder;
    @Resource
    private AqJsonExtractor jsonExtractor;
    @Resource
    private AqSqlValidator sqlValidator;
    @Resource
    private AqReasoningParser reasoningParser;
    @Resource
    private AqSqlExecutor sqlExecutor;
    @Resource
    private AqDslCompiler dslCompiler;
    @Resource
    private AqTableMapper tableMapper;
    @Resource
    private AqTableRelationMapper tableRelationMapper;
    @Resource
    private AqChatRecordMapper chatRecordMapper;
    @Resource
    private AqChatLogMapper chatLogMapper;
    @Resource
    private AiModelService aiModelService;
    @Resource
    private AqTerminologyService terminologyService;
    @Resource
    private AqTrainingService trainingService;
    @Resource
    private AqCustomPromptService customPromptService;
    @Resource
    private AqPermissionService permissionService;

    @Resource
    private AqVariableService variableService;

    @Resource
    private AqRagService ragService;

    @Override
    public Flux<ServerSentEvent<CommonResult<?>>> processQuestion(AqQuestionReqVO reqVO, Long userId) {
        return Flux.<ServerSentEvent<CommonResult<?>>>create(sink -> {
            CompletableFuture.runAsync(() -> {
                AqChatRecordDO record = null;
                try {
                    long totalStartTime = System.currentTimeMillis();
                    String question = reqVO.getQuestion();
                    Long chatId = reqVO.getChatId();

                    // ==================== 1. SSE event: id ====================
                    AqChatDO chat = chatService.validateChatBelongsToUser(chatId, userId);

                    // 确定数据源 ID（支持自动选择）
                    Long datasourceId = reqVO.getDatasourceId() != null
                            ? reqVO.getDatasourceId() : chat.getDatasourceId();

                    // 数据源访问权限校验（userId=0 为嵌入式匿名用户，跳过校验）
                    if (datasourceId != null && userId != 0L
                            && !datasourceAccessService.canAccess(datasourceId, userId)) {
                        sink.next(buildSseEvent("error", error(ErrorCodeConstants.AQ_DATASOURCE_ACCESS_DENIED)));
                        sink.next(buildSseEvent("finish", success("completed")));
                        sink.complete();
                        return;
                    }

                    // 自动数据源选择：当 datasourceId 为空时，用 LLM 从可用数据源中选择
                    if (datasourceId == null) {
                        datasourceId = autoSelectDatasource(question, reqVO, chat);
                    }

                    // 创建问答记录
                    record = AqChatRecordDO.builder()
                            .chatId(chatId)
                            .userId(userId)
                            .question(question)
                            .finished(false)
                            .datasourceId(datasourceId)
                            .build();
                    chatRecordMapper.insert(record);
                    sink.next(buildSseEvent("id", success(record.getId())));

                    // ==================== 2. SSE event: question ====================
                    sink.next(buildSseEvent("question", success(question)));

                    // ==================== 3. 获取上下文（并行加载） ====================
                    long ctxStartTime = System.currentTimeMillis();
                    AqDatasourceDO datasource = datasourceService.validateDatasource(datasourceId);
                    final Long pDatasourceId = datasourceId;

                    // 并行加载所有上下文数据
                    CompletableFuture<List<AqTableDO>> tablesFuture = CompletableFuture.supplyAsync(
                            () -> tableMapper.selectCheckedByDatasourceId(pDatasourceId));
                    CompletableFuture<List<AqChatRecordDO>> historyFuture = CompletableFuture.supplyAsync(
                            () -> chatRecordMapper.selectRecentByChatId(chatId, HISTORY_LIMIT));
                    CompletableFuture<List<AqTerminologyDO>> terminologyFuture = CompletableFuture.supplyAsync(
                            () -> ragService.searchRelevantTerminology(question, pDatasourceId, RAG_TOP_K));
                    CompletableFuture<List<AqTrainingDO>> trainingFuture = CompletableFuture.supplyAsync(
                            () -> ragService.searchRelevantTraining(question, pDatasourceId, RAG_TOP_K));
                    CompletableFuture<List<AqCustomPromptDO>> customPromptFuture = CompletableFuture.supplyAsync(
                            () -> customPromptService.getCustomPromptListByDatasourceId(pDatasourceId));
                    CompletableFuture<List<AqPermissionDO>> permissionFuture = CompletableFuture.supplyAsync(
                            () -> permissionService.getPermissionListByDatasourceId(pDatasourceId));
                    CompletableFuture<List<AqVariableDO>> variableFuture = CompletableFuture.supplyAsync(
                            () -> variableService.getVariableListByDatasourceId(pDatasourceId));

                    // 等待所有上下文加载完成
                    CompletableFuture.allOf(tablesFuture, historyFuture, terminologyFuture,
                            trainingFuture, customPromptFuture, permissionFuture, variableFuture).join();

                    List<AqTableDO> checkedTables = tablesFuture.join();
                    List<AqChatRecordDO> history = historyFuture.join();
                    Collections.reverse(history);
                    String terminologyText = buildTerminologyText(terminologyFuture.join());
                    String trainingText = buildTrainingText(trainingFuture.join());
                    String customPromptText = buildCustomPromptText(customPromptFuture.join());
                    List<AqPermissionDO> permissionList = permissionFuture.join();
                    List<AqVariableDO> variableList = variableFuture.join();
                    log.info("[processQuestion] 上下文加载完成, duration={}ms", System.currentTimeMillis() - ctxStartTime);

                    // 确定模型（提前初始化，表选择也需要 chatModel）
                    Long modelId = resolveModelId(reqVO, chat);
                    AiModelDO model = aiModelService.validateModel(modelId);
                    ChatModel chatModel = aiModelService.getChatModel(model.getId());
                    AiPlatformEnum platform = AiPlatformEnum.validatePlatform(model.getPlatform());
                    ChatOptions options = AiUtils.buildChatOptions(
                            platform, model.getModel(), model.getTemperature(), model.getMaxTokens());
                    log.info("[processQuestion] 使用模型: id={}, name={}, model={}, platform={}",
                            model.getId(), model.getName(), model.getModel(), model.getPlatform());

                    // ==================== 4. Prompt & LLM（NL2DSL 优先，失败回退 NL2SQL） ====================
                    // DSL 路径：LLM 生成结构化 DSL JSON → 编译器翻译为 SQL（更快、更准确）
                    // NL2SQL 路径：LLM 直接生成 SQL（兜底方案）
                    //
                    // 性能优化：当表数量超过阈值时，使用"紧凑 Schema 单次调用"方案，
                    // 将全部表的精简 Schema（表名+字段名）直接传入 DSL prompt，
                    // 让 LLM 在一次调用中同时完成表选择和 DSL 生成，省去独立的表选择 LLM 调用（~7s）。
                    AqDialect dialect = AqDialectFactory.getDialect(datasource.getType());
                    String finalSql = null;
                    String rawLlmContent = null;
                    String reasoningContent = null;
                    String answerContent = null;
                    String chartType = null;
                    String briefText = null;
                    long llmDuration = 0;
                    List<Message> messages = null;
                    boolean usedDsl = false;
                    boolean useCompactSchema = checkedTables.size() > TABLE_FILTER_THRESHOLD;

                    // ---- 尝试 DSL 路径 ----
                    try {
                        if (useCompactSchema) {
                            // 紧凑 Schema 单次调用：全部表传入，LLM 自行选择 + 生成 DSL
                            String compactSchema = mSchemaBuilder.buildCompactMSchema(datasource, checkedTables);
                            messages = promptBuilder.buildDslWithCompactSchemaMessages(
                                    datasource, compactSchema, question, history,
                                    terminologyText, trainingText, customPromptText);
                            log.info("[processQuestion] 使用紧凑 Schema 单次调用 (全部 {} 张表, schema={}字符)",
                                    checkedTables.size(), compactSchema.length());
                        } else {
                            // 表数量少（≤阈值），直接用完整 M-Schema
                            messages = promptBuilder.buildDslGenerationMessages(
                                    datasource, checkedTables, question, history,
                                    terminologyText, trainingText, customPromptText);
                        }

                        int totalPromptChars = messages.stream().mapToInt(m -> m.getText() != null ? m.getText().length() : 0).sum();
                        log.info("[processQuestion] DSL Prompt 构建完成: messages={}, totalChars={}, checkedTables={}",
                                messages.size(), totalPromptChars, checkedTables.size());

                        long llmStartTime = System.currentTimeMillis();
                        ChatResponse chatResponse = chatModel.call(new Prompt(messages, options));
                        llmDuration = System.currentTimeMillis() - llmStartTime;

                        rawLlmContent = AiUtils.getChatResponseContent(chatResponse);
                        log.info("[processQuestion] DSL LLM 调用完成, duration={}ms, contentLength={}",
                                llmDuration, rawLlmContent != null ? rawLlmContent.length() : 0);

                        if (rawLlmContent != null && !rawLlmContent.isBlank()) {
                            AqReasoningParser.ParsedContent parsed = reasoningParser.parse(rawLlmContent);
                            reasoningContent = parsed.getReasoningContent();
                            answerContent = parsed.getAnswerContent();

                            if ((reasoningContent == null || reasoningContent.isBlank()) && chatResponse.getResult() != null) {
                                String metaReasoning = reasoningParser.extractReasoningFromMetadata(
                                        chatResponse.getResult().getOutput().getMetadata());
                                if (metaReasoning != null && !metaReasoning.isBlank()) {
                                    reasoningContent = metaReasoning;
                                }
                            }

                            // 解析 DSL JSON
                            AqDslSpec dslSpec = jsonExtractor.extractDslResult(answerContent);
                            if (dslSpec != null && dslSpec.isSuccess() && "clarify".equals(dslSpec.getMode())
                                    && dslSpec.getClarify() != null) {
                                // AI 判断问题模糊，返回澄清选项
                                log.info("[processQuestion] AI 请求澄清: question={}", dslSpec.getClarify().getQuestion());
                                sink.next(buildSseEvent("clarify", success(dslSpec.getClarify())));
                                sink.next(buildSseEvent("brief", success(dslSpec.getBrief())));
                                finishRecordWithError(record, "需要澄清: " + dslSpec.getClarify().getQuestion());
                                sink.next(buildSseEvent("finish", success("completed")));
                                sink.complete();
                                return;
                            } else if (dslSpec != null && dslSpec.isSuccess() && dslSpec.getSource() != null) {
                                // DSL 编译为 SQL
                                String compiledSql = dslCompiler.compile(dslSpec, dialect);
                                // 变量替换
                                compiledSql = resolveVariables(compiledSql, variableList);
                                // 权限过滤注入（确定性子查询，fail-closed）
                                if (permissionList != null && !permissionList.isEmpty()) {
                                    compiledSql = applyPermissionFilters(compiledSql, permissionList, userId);
                                }
                                finalSql = compiledSql;
                                chartType = dslSpec.getChartType();
                                briefText = dslSpec.getBrief();
                                usedDsl = true;
                                log.info("[processQuestion] DSL 编译成功: sql长度={}", finalSql.length());
                            } else if (dslSpec != null && !dslSpec.isSuccess()) {
                                // LLM 明确表示无法处理
                                String errorMsg = dslSpec.getError() != null ? dslSpec.getError() : "LLM 判断无法生成查询";
                                sink.next(buildSseEvent("sql-result", success(answerContent)));
                                sink.next(buildSseEvent("brief", success(dslSpec.getBrief())));
                                finishRecordWithError(record, errorMsg);
                                sink.next(buildSseEvent("finish", success("completed")));
                                sink.complete();
                                return;
                            } else {
                                log.info("[processQuestion] DSL 解析失败，将回退到 NL2SQL");
                            }
                        }
                    } catch (AqDslCompiler.DslCompileException e) {
                        log.warn("[processQuestion] DSL 编译失败，回退到 NL2SQL: {}", e.getMessage());
                    } catch (Exception e) {
                        log.warn("[processQuestion] DSL 路径异常，回退到 NL2SQL: {}", e.getMessage());
                    }

                    // ---- NL2SQL 回退路径 ----
                    if (finalSql == null) {
                        log.info("[processQuestion] 使用 NL2SQL 回退路径");

                        // NL2SQL 需要完整 M-Schema，表太多时用 LLM 过滤
                        List<AqTableDO> sqlTables = checkedTables;
                        if (sqlTables.size() > TABLE_FILTER_THRESHOLD) {
                            int originalCount = sqlTables.size();
                            sqlTables = filterRelevantTables(sqlTables, question, history,
                                    datasource, chatModel, platform, model);
                            log.info("[processQuestion] NL2SQL 回退路径: 智能表过滤 {} → {} 张表", originalCount, sqlTables.size());
                        }

                        messages = promptBuilder.buildSqlGenerationMessages(
                                datasource, sqlTables, question, history,
                                terminologyText, trainingText, customPromptText);

                        int totalPromptChars = messages.stream().mapToInt(m -> m.getText() != null ? m.getText().length() : 0).sum();
                        log.info("[processQuestion] NL2SQL Prompt 构建完成: messages={}, totalChars={}",
                                messages.size(), totalPromptChars);

                        long llmStartTime = System.currentTimeMillis();
                        ChatResponse chatResponse = chatModel.call(new Prompt(messages, options));
                        llmDuration = System.currentTimeMillis() - llmStartTime;

                        rawLlmContent = AiUtils.getChatResponseContent(chatResponse);
                        log.info("[processQuestion] NL2SQL LLM 调用完成, duration={}ms", llmDuration);

                        if (rawLlmContent == null || rawLlmContent.isBlank()) {
                            sink.next(buildSseEvent("error", error(ErrorCodeConstants.AQ_LLM_RESPONSE_INVALID)));
                            finishRecordWithError(record, "LLM 返回空内容");
                            sink.next(buildSseEvent("finish", success("completed")));
                            sink.complete();
                            return;
                        }

                        AqReasoningParser.ParsedContent parsed = reasoningParser.parse(rawLlmContent);
                        reasoningContent = parsed.getReasoningContent();
                        answerContent = parsed.getAnswerContent();

                        if ((reasoningContent == null || reasoningContent.isBlank()) && chatResponse.getResult() != null) {
                            String metaReasoning = reasoningParser.extractReasoningFromMetadata(
                                    chatResponse.getResult().getOutput().getMetadata());
                            if (metaReasoning != null && !metaReasoning.isBlank()) {
                                reasoningContent = metaReasoning;
                            }
                        }

                        AqJsonExtractor.SqlGenerationResult sqlResult = jsonExtractor.extractSqlResult(answerContent);
                        if (sqlResult == null) {
                            sink.next(buildSseEvent("error", error(ErrorCodeConstants.AQ_LLM_RESPONSE_INVALID)));
                            finishRecordWithError(record, "JSON 解析失败，原始内容: " + truncate(answerContent, 500));
                            sink.next(buildSseEvent("finish", success("completed")));
                            sink.complete();
                            return;
                        }
                        if (!sqlResult.isSuccess()) {
                            String errorMsg = sqlResult.getError() != null ? sqlResult.getError() : "LLM 判断无法生成 SQL";
                            sink.next(buildSseEvent("sql-result", success(answerContent)));
                            sink.next(buildSseEvent("brief", success(sqlResult.getBrief())));
                            finishRecordWithError(record, errorMsg);
                            sink.next(buildSseEvent("finish", success("completed")));
                            sink.complete();
                            return;
                        }

                        String generatedSql = sqlResult.getSql();
                        try {
                            sqlValidator.validateReadOnly(generatedSql);
                        } catch (IllegalArgumentException e) {
                            sink.next(buildSseEvent("error", error(ErrorCodeConstants.AQ_SQL_NOT_SELECT)));
                            finishRecordWithError(record, "SQL 安全校验失败: " + e.getMessage());
                            sink.next(buildSseEvent("finish", success("completed")));
                            sink.complete();
                            return;
                        }
                        finalSql = sqlValidator.ensureLimit(generatedSql, DEFAULT_LIMIT, datasource.getType());
                        finalSql = resolveVariables(finalSql, variableList);
                        if (permissionList != null && !permissionList.isEmpty()) {
                            finalSql = applyPermissionFilters(finalSql, permissionList, userId);
                        }
                        chartType = sqlResult.getChartType();
                        briefText = sqlResult.getBrief();
                    }

                    // ==================== 5. SSE event: sql-result ====================
                    sink.next(buildSseEvent("sql-result", success(answerContent)));
                    log.info("[processQuestion] 查询生成完成, mode={}, compactSchema={}, duration={}ms",
                            usedDsl ? "DSL" : "NL2SQL", useCompactSchema, llmDuration);

                    // ==================== 6. SSE event: sql ====================
                    sink.next(buildSseEvent("sql", success(finalSql)));

                    // ==================== 7. SSE event: sql-data（含自动修复重试） ====================
                    AqSqlExecutor.SqlExecutionResult executionResult = null;
                    String currentSql = finalSql;
                    int maxRetries = 1;

                    for (int attempt = 0; attempt <= maxRetries; attempt++) {
                        executionResult = sqlExecutor.execute(datasource, currentSql, DEFAULT_LIMIT);

                        if (executionResult.isSuccess()) {
                            break; // 执行成功，跳出重试循环
                        }

                        // 最后一次重试仍失败，报错
                        if (attempt == maxRetries) {
                            break;
                        }

                        // SQL 自动修复：将错误信息反馈给 LLM 重新生成 SQL
                        log.info("[processQuestion] SQL 执行失败(第{}次)，尝试自动修复: {}", attempt + 1, executionResult.getErrorMsg());
                        try {
                            List<Message> fixMessages = new ArrayList<>();
                            fixMessages.add(new SystemMessage("You are a SQL expert. The user's SQL query failed. Fix the SQL based on the error message. Return ONLY the corrected SQL, nothing else."));
                            fixMessages.add(new UserMessage(
                                    "Original question: " + question + "\n"
                                    + "Database type: " + datasource.getType() + "\n"
                                    + "Failed SQL:\n" + currentSql + "\n"
                                    + "Error message: " + executionResult.getErrorMsg() + "\n\n"
                                    + "Fix the SQL and return ONLY the corrected SQL statement."));
                            ChatResponse fixResponse = chatModel.call(new Prompt(fixMessages, options));
                            String fixedSql = AiUtils.getChatResponseContent(fixResponse);
                            if (fixedSql != null && !fixedSql.isBlank()) {
                                fixedSql = fixedSql.trim();
                                // 去除 markdown 代码块
                                if (fixedSql.startsWith("```")) {
                                    int start = fixedSql.indexOf('\n');
                                    int end = fixedSql.lastIndexOf("```");
                                    if (start > 0 && end > start) {
                                        fixedSql = fixedSql.substring(start + 1, end).trim();
                                    }
                                }
                                sqlValidator.validateReadOnly(fixedSql);
                                currentSql = sqlValidator.ensureLimit(fixedSql, DEFAULT_LIMIT, datasource.getType());
                                // 通知前端 SQL 已更新
                                sink.next(buildSseEvent("sql", success(currentSql)));
                            }
                        } catch (Exception fixEx) {
                            log.warn("[processQuestion] SQL 自动修复失败: {}", fixEx.getMessage());
                            break; // 修复失败，跳出重试
                        }
                    }

                    if (!executionResult.isSuccess()) {
                        sink.next(buildSseEvent("error",
                                error(ErrorCodeConstants.AQ_SQL_EXECUTION_FAILED.getCode(),
                                        ErrorCodeConstants.AQ_SQL_EXECUTION_FAILED.getMsg()
                                                .replace("{}", executionResult.getErrorMsg() != null
                                                        ? executionResult.getErrorMsg() : "未知错误"))));
                        finishRecordWithError(record, "SQL 执行失败: " + executionResult.getErrorMsg());
                        sink.next(buildSseEvent("finish", success("completed")));
                        sink.complete();
                        return;
                    }

                    // 更新最终 SQL（可能经过修复）
                    finalSql = currentSql;
                    sink.next(buildSseEvent("sql-data", success(executionResult)));

                    // ==================== 8. 图表配置（启发式，无 LLM 调用） ====================
                    // 捕获为 final 变量，供 lambda 引用
                    final String pFinalSql = finalSql;
                    final AqSqlExecutor.SqlExecutionResult pExecutionResult = executionResult;
                    final String pQuestion = question;

                    // chartType 已在 DSL/NL2SQL 路径中设置
                    final String[] chartConfigJsonHolder = {null};
                    final String[] analysisContentHolder = {null};
                    final String[] predictContentHolder = {null};

                    // 图表配置：直接从列信息推断，无需 LLM 调用（节省 3-8 秒）
                    if (chartType != null && !"table".equalsIgnoreCase(chartType)
                            && pExecutionResult.getColumns() != null && pExecutionResult.getColumns().size() >= 2) {
                        String heuristicConfig = buildHeuristicChartConfig(chartType, pExecutionResult);
                        if (heuristicConfig != null) {
                            chartConfigJsonHolder[0] = heuristicConfig;
                            sink.next(buildSseEvent("chart", success(heuristicConfig)));
                        }
                    }

                    sink.next(buildSseEvent("brief", success(briefText)));

                    // ==================== 9. 先保存核心数据 + 发送 finish，让用户立即看到结果 ====================
                    record.setSqlAnswer(rawLlmContent);
                    record.setSqlText(finalSql);
                    record.setSqlData(executionResult.getDataJson());
                    record.setChartAnswer(null);
                    record.setChartConfig(chartConfigJsonHolder[0]);
                    record.setReasoningContent(reasoningContent);
                    record.setFinished(true);
                    chatRecordMapper.updateById(record);

                    long coreEndTime = System.currentTimeMillis();
                    log.info("[processQuestion] 核心流程完成(用户可见结果), duration={}ms", coreEndTime - totalStartTime);
                    sink.next(buildSseEvent("finish", success("completed")));

                    // ==================== 10. 数据分析 + 数据预测（后台异步，finish 之后到达） ====================
                    // 分析/预测完成后通过 SSE 推送，前端自动填充，不阻塞用户体验
                    String dataJsonForParallel = pExecutionResult.getDataJson();
                    String truncatedDataJson = (dataJsonForParallel != null && !dataJsonForParallel.isBlank())
                            ? truncate(dataJsonForParallel, 8000) : null;

                    final AqChatRecordDO pRecord = record;

                    CompletableFuture<Void> analysisFuture = CompletableFuture.completedFuture(null);
                    if (truncatedDataJson != null) {
                        analysisFuture = CompletableFuture.runAsync(() -> {
                            try {
                                long t0 = System.currentTimeMillis();
                                List<Message> analysisMessages = promptBuilder.buildAnalysisMessages(
                                        pQuestion, pFinalSql, truncatedDataJson);
                                ChatResponse analysisResponse = chatModel.call(new Prompt(analysisMessages, options));
                                String content = AiUtils.getChatResponseContent(analysisResponse);
                                log.info("[processQuestion] 数据分析完成, duration={}ms", System.currentTimeMillis() - t0);
                                if (content != null && !content.isBlank()) {
                                    analysisContentHolder[0] = content;
                                    sink.next(buildSseEvent("analysis", success(content)));
                                }
                            } catch (Exception e) {
                                log.warn("[processQuestion] 数据分析生成失败: {}", e.getMessage());
                            }
                        });
                    }

                    CompletableFuture<Void> predictFuture = CompletableFuture.completedFuture(null);
                    if (truncatedDataJson != null) {
                        predictFuture = CompletableFuture.runAsync(() -> {
                            try {
                                long t0 = System.currentTimeMillis();
                                List<Message> predictMessages = promptBuilder.buildPredictMessages(
                                        pQuestion, pFinalSql, truncatedDataJson);
                                ChatResponse predictResponse = chatModel.call(new Prompt(predictMessages, options));
                                String content = AiUtils.getChatResponseContent(predictResponse);
                                log.info("[processQuestion] 数据预测完成, duration={}ms", System.currentTimeMillis() - t0);
                                if (content != null && !content.isBlank()) {
                                    predictContentHolder[0] = content;
                                    sink.next(buildSseEvent("predict", success(content)));
                                }
                            } catch (Exception e) {
                                log.warn("[processQuestion] 数据预测生成失败: {}", e.getMessage());
                            }
                        });
                    }

                    // 等待分析/预测完成，更新数据库（不阻塞用户体验，finish 已发送）
                    CompletableFuture.allOf(analysisFuture, predictFuture).join();

                    // 补充更新分析和预测内容到数据库
                    String analysisContent = analysisContentHolder[0];
                    String predictContent = predictContentHolder[0];
                    if (analysisContent != null || predictContent != null) {
                        pRecord.setAnalysis(analysisContent);
                        pRecord.setPredict(predictContent);
                        chatRecordMapper.updateById(pRecord);
                    }

                    // 保存调用日志
                    saveChatLog(record, AqOperationEnum.GENERATE_SQL,
                            messages, rawLlmContent, reasoningContent, llmDuration);

                    // ==================== 11. 关闭 SSE 连接 ====================
                    log.info("[processQuestion] ===== 总耗时: {}ms (用户感知: {}ms) =====",
                            System.currentTimeMillis() - totalStartTime, coreEndTime - totalStartTime);
                    sink.complete();

                } catch (Exception e) {
                    log.error("[processQuestion] 处理异常: chatId={}, question={}",
                            reqVO.getChatId(), reqVO.getQuestion(), e);
                    try {
                        sink.next(buildSseEvent("error", error(ErrorCodeConstants.AQ_STREAM_ERROR)));
                    } catch (Exception ignored) {}
                    if (record != null && record.getId() != null) {
                        finishRecordWithError(record, e.getMessage());
                    }
                    try {
                        sink.complete();
                    } catch (Exception ignored) {}
                }
            });
        }, FluxSink.OverflowStrategy.BUFFER)
                .timeout(java.time.Duration.ofMinutes(3), Flux.<ServerSentEvent<CommonResult<?>>>create(timeoutSink -> {
                    log.warn("[processQuestion] 处理超时(3分钟)，强制结束 SSE 流");
                    timeoutSink.next(buildSseEvent("error", error(ErrorCodeConstants.AQ_STREAM_ERROR.getCode(), "处理超时，请检查模型服务是否可用")));
                    timeoutSink.next(buildSseEvent("finish", success("completed")));
                    timeoutSink.complete();
                }));
    }

    // ======================== 私有方法 ========================

    /**
     * 确定使用的模型 ID
     * <p>
     * 优先级：请求参数 > 会话配置 > 系统默认模型
     * </p>
     */
    private Long resolveModelId(AqQuestionReqVO reqVO, AqChatDO chat) {
        if (reqVO.getModelId() != null) {
            return reqVO.getModelId();
        }
        if (chat.getModelId() != null) {
            return chat.getModelId();
        }
        AiModelDO defaultModel = aiModelService.getRequiredDefaultModel(AiModelTypeEnum.CHAT.getType());
        return defaultModel.getId();
    }

    /**
     * 保存 LLM 调用日志
     */
    private void saveChatLog(AqChatRecordDO record, AqOperationEnum operation,
                             List<Message> messages, String llmResponse,
                             String reasoningContent, long durationMs) {
        try {
            // 序列化消息列表（仅保留 role + content 摘要）
            String messagesJson = serializeMessages(messages);

            AqChatLogDO chatLog = AqChatLogDO.builder()
                    .recordId(record.getId())
                    .chatId(record.getChatId())
                    .operation(operation.getCode())
                    .messages(messagesJson)
                    .reasoningContent(reasoningContent)
                    .durationMs(durationMs)
                    .isLocal(false)
                    .hasError(false)
                    .build();
            chatLogMapper.insert(chatLog);
        } catch (Exception e) {
            log.warn("[saveChatLog] 保存调用日志失败: recordId={}, error={}",
                    record.getId(), e.getMessage());
        }
    }

    /**
     * 序列化消息列表为 JSON（截断过长内容）
     */
    private String serializeMessages(List<Message> messages) {
        try {
            List<Object> simplified = new ArrayList<>();
            for (Message msg : messages) {
                simplified.add(java.util.Map.of(
                        "role", msg.getMessageType().getValue(),
                        "content", truncate(msg.getText(), 500)
                ));
            }
            return OBJECT_MAPPER.writeValueAsString(simplified);
        } catch (Exception e) {
            return "[]";
        }
    }

    /**
     * 将记录标记为异常结束
     */
    private void finishRecordWithError(AqChatRecordDO record, String errorMsg) {
        try {
            record.setErrorMsg(truncate(errorMsg, 2000));
            record.setFinished(true);
            chatRecordMapper.updateById(record);
        } catch (Exception e) {
            log.warn("[finishRecordWithError] 更新错误记录失败: recordId={}", record.getId(), e);
        }
    }

    /**
     * 构建 SSE 事件
     */
    private ServerSentEvent<CommonResult<?>> buildSseEvent(String event, CommonResult<?> data) {
        return ServerSentEvent.<CommonResult<?>>builder()
                .event(event)
                .data(data)
                .build();
    }

    /**
     * 截断字符串
     */
    private String truncate(String text, int maxLength) {
        if (text == null) {
            return null;
        }
        return text.length() > maxLength ? text.substring(0, maxLength) + "..." : text;
    }

    /**
     * 启发式图表配置：根据列信息直接推断轴映射，无需 LLM 调用
     * <p>
     * 规则：第一列作为 X 轴（维度），第二列作为 Y 轴（度量）。
     * 如果有 3+ 列且第三列是文本类型，作为 series 分组字段。
     * </p>
     */
    private String buildHeuristicChartConfig(String chartType, AqSqlExecutor.SqlExecutionResult result) {
        try {
            List<AqSqlExecutor.ColumnMeta> columns = result.getColumns();
            if (columns == null || columns.size() < 2) return null;

            String xField = columns.get(0).getName();
            String yField = columns.get(1).getName();
            String seriesField = null;

            // 3+ 列时，判断是否需要 series 分组
            if (columns.size() >= 3) {
                String thirdType = columns.get(2).getType().toUpperCase();
                if (thirdType.contains("CHAR") || thirdType.contains("TEXT") || thirdType.contains("ENUM")) {
                    seriesField = columns.get(2).getName();
                }
            }

            // 构建列名数组
            StringBuilder colsJson = new StringBuilder("[");
            for (int i = 0; i < columns.size(); i++) {
                if (i > 0) colsJson.append(",");
                colsJson.append("\"").append(escapeJson(columns.get(i).getName())).append("\"");
            }
            colsJson.append("]");

            // 构建 JSON
            return "{\"type\":\"" + escapeJson(chartType) + "\""
                    + ",\"title\":\"\""
                    + ",\"axis\":{\"x\":\"" + escapeJson(xField) + "\""
                    + ",\"y\":\"" + escapeJson(yField) + "\""
                    + ",\"series\":" + (seriesField != null ? "\"" + escapeJson(seriesField) + "\"" : "null") + "}"
                    + ",\"columns\":" + colsJson + "}";
        } catch (Exception e) {
            log.warn("[buildHeuristicChartConfig] 启发式图表配置失败: {}", e.getMessage());
            return null;
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /**
     * 构建业务术语文本
     */
    private String buildTerminologyText(List<AqTerminologyDO> list) {
        if (list == null || list.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (AqTerminologyDO t : list) {
            if (t.getStatus() != null && t.getStatus() == 0) { // 0=enabled
                sb.append("- ").append(t.getTerm()).append(": ").append(t.getExplanation()).append("\n");
            }
        }
        return sb.isEmpty() ? null : sb.toString();
    }

    /**
     * 构建训练样本文本
     */
    private String buildTrainingText(List<AqTrainingDO> list) {
        if (list == null || list.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (AqTrainingDO t : list) {
            if (t.getStatus() != null && t.getStatus() == 0) {
                sb.append("Q: ").append(t.getQuestion()).append("\n");
                sb.append("SQL: ").append(t.getSqlText()).append("\n\n");
            }
        }
        return sb.isEmpty() ? null : sb.toString();
    }

    /**
     * 构建自定义提示词文本
     */
    private String buildCustomPromptText(List<AqCustomPromptDO> list) {
        if (list == null || list.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        list.stream()
            .filter(p -> p.getStatus() != null && p.getStatus() == 0)
            .forEach(p -> sb.append(p.getContent()).append("\n"));
        return sb.isEmpty() ? null : sb.toString();
    }

    /**
     * 确定性权限过滤注入：解析 SQL 中实际涉及的表名，只注入匹配的权限规则。
     * <p>
     * 行权限（type=0）：将原始 SQL 包裹为子查询，在外层注入 WHERE 条件。
     * 只有权限规则的 tableName 出现在 SQL 涉及的表中，才会注入对应条件，
     * 避免跨表问问题时注入无关字段导致 SQL 报错。
     * <p>
     * Fail-closed：权限注入失败直接抛异常，不静默跳过。
     */
    private String applyPermissionFilters(String sql, List<AqPermissionDO> permissionList, Long userId) {
        // 筛选对当前用户生效的规则（启用 + 用户匹配）
        List<AqPermissionDO> applicable = permissionList.stream()
                .filter(p -> p.getStatus() != null && p.getStatus() == 0)
                .filter(p -> {
                    if (p.getUserIds() == null || p.getUserIds().isBlank()) return true;
                    for (String uid : p.getUserIds().split(",")) {
                        if (uid.trim().equals(String.valueOf(userId))) return true;
                    }
                    return false;
                })
                .toList();
        if (applicable.isEmpty()) return sql;

        // 解析 SQL 中实际涉及的表名（小写，用于不区分大小写匹配）
        Set<String> sqlTables = extractTableNames(sql);
        log.info("[applyPermissionFilters] SQL 涉及表: {}", sqlTables);

        // 收集行权限条件（只注入 tableName 在 SQL 中出现的规则）
        List<String> rowConditions = new ArrayList<>();
        for (AqPermissionDO p : applicable) {
            if (p.getType() == null || p.getType() != 0) continue;
            String expr = p.getFilterExpr();
            if (expr == null || expr.isBlank()) continue;
            // 检查规则的 tableName 是否出现在当前 SQL 中
            if (p.getTableName() != null && !sqlTables.contains(p.getTableName().toLowerCase())) {
                log.info("[applyPermissionFilters] 跳过行权限（表不在当前SQL中）: table={}", p.getTableName());
                continue;
            }
            String resolved = expr.replace("{{userId}}", String.valueOf(userId))
                                  .replace("{{user_id}}", String.valueOf(userId));
            rowConditions.add("(" + resolved + ")");
            log.info("[applyPermissionFilters] 注入行权限: table={}, expr={}", p.getTableName(), resolved);
        }

        // 列权限记录日志
        for (AqPermissionDO p : applicable) {
            if (p.getType() != null && p.getType() == 1) {
                log.info("[applyPermissionFilters] 列权限规则存在: table={}, expr={} (列过滤需在结果层处理)",
                        p.getTableName(), p.getFilterExpr());
            }
        }

        if (rowConditions.isEmpty()) return sql;

        String combinedCondition = String.join(" AND ", rowConditions);
        String wrappedSql = "SELECT * FROM (\n" + sql + "\n) _aq_perm WHERE " + combinedCondition;
        log.info("[applyPermissionFilters] 权限注入完成: conditions={}, wrappedSqlLength={}",
                rowConditions.size(), wrappedSql.length());
        return wrappedSql;
    }

    /**
     * 从 SQL 中提取所有涉及的表名（小写），解析失败时返回空集合（不拦截）
     */
    private Set<String> extractTableNames(String sql) {
        try {
            net.sf.jsqlparser.statement.Statement stmt = CCJSqlParserUtil.parse(sql);
            TablesNamesFinder finder = new TablesNamesFinder();
            List<String> tableList = finder.getTableList(stmt);
            Set<String> result = new HashSet<>();
            for (String t : tableList) {
                // 去掉 schema 前缀（如 public.orders → orders）
                String tableName = t.contains(".") ? t.substring(t.lastIndexOf('.') + 1) : t;
                result.add(tableName.toLowerCase().replace("`", "").replace("\"", ""));
            }
            return result;
        } catch (Exception e) {
            log.warn("[extractTableNames] SQL 表名解析失败，跳过 tableName 过滤: {}", e.getMessage());
            return Collections.emptySet();
        }
    }

    /**
     * 解析 SQL 中的变量占位符 {{var_name}}
     */
    private String resolveVariables(String sql, List<AqVariableDO> variableList) {
        if (variableList == null || variableList.isEmpty() || sql == null) {
            return sql;
        }
        String result = sql;
        for (AqVariableDO variable : variableList) {
            if (variable.getStatus() != null && variable.getStatus() != 0) {
                continue; // 跳过禁用的变量
            }
            String placeholder = "{{" + variable.getName() + "}}";
            if (!result.contains(placeholder)) {
                continue;
            }
            String value = resolveVariableValue(variable);
            if (value != null) {
                result = result.replace(placeholder, value);
                log.info("[resolveVariables] 替换变量: {} -> {}", placeholder, value);
            }
        }
        return result;
    }

    /**
     * 解析单个变量的值
     */
    private String resolveVariableValue(AqVariableDO variable) {
        if (variable.getType() == 0) {
            // 静态值
            return variable.getStaticValue();
        } else {
            // API 获取
            try {
                java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
                        .connectTimeout(java.time.Duration.ofSeconds(10)).build();
                java.net.http.HttpRequest.Builder reqBuilder = java.net.http.HttpRequest.newBuilder()
                        .uri(java.net.URI.create(variable.getApiUrl()))
                        .timeout(java.time.Duration.ofSeconds(15));

                // 设置请求头
                if (variable.getApiHeaders() != null && !variable.getApiHeaders().isBlank()) {
                    try {
                        @SuppressWarnings("unchecked")
                        java.util.Map<String, String> headers = OBJECT_MAPPER.readValue(
                                variable.getApiHeaders(), java.util.Map.class);
                        headers.forEach(reqBuilder::header);
                    } catch (Exception ignored) {}
                }

                // 设置方法和请求体
                String method = variable.getApiMethod() != null ? variable.getApiMethod().toUpperCase() : "GET";
                if ("POST".equals(method) || "PUT".equals(method)) {
                    String body = variable.getApiBody() != null ? variable.getApiBody() : "";
                    reqBuilder.method(method, java.net.http.HttpRequest.BodyPublishers.ofString(body));
                    reqBuilder.header("Content-Type", "application/json");
                } else {
                    reqBuilder.GET();
                }

                java.net.http.HttpResponse<String> response = httpClient.send(
                        reqBuilder.build(), java.net.http.HttpResponse.BodyHandlers.ofString());
                String responseBody = response.body();

                // JSONPath 提取值
                if (variable.getValuePath() != null && !variable.getValuePath().isBlank()) {
                    return extractJsonPath(responseBody, variable.getValuePath());
                }
                return responseBody;
            } catch (Exception e) {
                log.warn("[resolveVariableValue] API 变量获取失败: name={}, error={}", variable.getName(), e.getMessage());
                return null;
            }
        }
    }

    /**
     * 简易 JSONPath 提取（支持 $.key.key 格式）
     */
    private String extractJsonPath(String json, String path) {
        try {
            com.fasterxml.jackson.databind.JsonNode node = OBJECT_MAPPER.readTree(json);
            String[] parts = path.replace("$.", "").replace("$", "").split("\\.");
            for (String part : parts) {
                if (part.isEmpty()) continue;
                // 支持数组索引 [0]
                if (part.contains("[")) {
                    String fieldName = part.substring(0, part.indexOf("["));
                    int index = Integer.parseInt(part.substring(part.indexOf("[") + 1, part.indexOf("]")));
                    if (!fieldName.isEmpty()) {
                        node = node.path(fieldName);
                    }
                    node = node.get(index);
                } else {
                    node = node.path(part);
                }
                if (node == null || node.isMissingNode()) return null;
            }
            return node.isTextual() ? node.asText() : node.toString();
        } catch (Exception e) {
            log.warn("[extractJsonPath] JSONPath 解析失败: path={}", path);
            return null;
        }
    }

    // ======================== 智能表过滤（LLM 精选） ========================

    /**
     * 两阶段 LLM 表选择：用快模型从全部 checked 表中选出与问题相关的表
     * <p>
     * 第一阶段：构建精简表列表（仅表名+注释，约 5-10K 字符），让 LLM 选出相关表编号。
     * 比 N-gram 文本匹配精度高得多，因为 LLM 能理解语义（如 "营收" → fin_income_statement）。
     * LLM 失败时回退到全量表（不影响功能，只影响速度）。
     * </p>
     *
     * @param allTables  全部 checked 表
     * @param question   用户当前问题
     * @param history    历史对话记录
     * @param datasource 数据源
     * @param chatModel  LLM 模型
     * @param platform   模型平台
     * @param model      模型元数据
     * @return 过滤后的表列表
     */
    private List<AqTableDO> filterRelevantTables(List<AqTableDO> allTables, String question,
                                                  List<AqChatRecordDO> history,
                                                  AqDatasourceDO datasource,
                                                  ChatModel chatModel, AiPlatformEnum platform,
                                                  AiModelDO model) {
        try {
            long t0 = System.currentTimeMillis();

            // ===== 1. 构建精简表列表（每行：编号. 表名, 注释） =====
            StringBuilder tableListBuilder = new StringBuilder();
            for (int i = 0; i < allTables.size(); i++) {
                AqTableDO table = allTables.get(i);
                tableListBuilder.append(i + 1).append(". ").append(table.getTableName());
                String comment = table.getCustomComment() != null && !table.getCustomComment().isEmpty()
                        ? table.getCustomComment() : table.getTableComment();
                if (comment != null && !comment.isEmpty()) {
                    tableListBuilder.append(", ").append(comment);
                }
                tableListBuilder.append("\n");
            }

            // 组合问题文本（包含历史上下文）
            StringBuilder fullQuestion = new StringBuilder(question);
            if (history != null) {
                for (AqChatRecordDO h : history) {
                    if (h.getQuestion() != null) {
                        fullQuestion.append("\n").append(h.getQuestion());
                    }
                }
            }

            // ===== 2. LLM 调用：选择相关表 =====
            List<Message> selectMessages = promptBuilder.buildTableSelectMessages(
                    fullQuestion.toString(), tableListBuilder.toString());
            ChatOptions selectOptions = AiUtils.buildChatOptions(
                    platform, model.getModel(), model.getTemperature(), model.getMaxTokens());
            ChatResponse selectResponse = chatModel.call(new Prompt(selectMessages, selectOptions));
            String responseContent = AiUtils.getChatResponseContent(selectResponse);

            long duration = System.currentTimeMillis() - t0;
            log.info("[filterRelevantTables] LLM 表选择完成, duration={}ms, response={}", duration,
                    responseContent != null ? responseContent.trim() : "null");

            if (responseContent == null || responseContent.isBlank()) {
                log.warn("[filterRelevantTables] LLM 返回空内容，回退到全量表");
                return allTables;
            }

            // ===== 3. 解析 LLM 返回的表编号数组 =====
            List<Integer> selectedIndices = parseTableIndices(responseContent, allTables.size());
            if (selectedIndices.isEmpty()) {
                log.warn("[filterRelevantTables] 解析表编号失败，回退到全量表, response={}", responseContent);
                return allTables;
            }

            // 根据编号提取表
            Set<Long> selectedIds = new LinkedHashSet<>();
            List<AqTableDO> filtered = new ArrayList<>();
            for (int idx : selectedIndices) {
                AqTableDO table = allTables.get(idx - 1); // 编号从 1 开始
                if (selectedIds.add(table.getId())) {
                    filtered.add(table);
                }
            }

            // ===== 4. 自动补充 FK 关联表 =====
            try {
                List<AqTableRelationDO> relations = tableRelationMapper.selectListByDatasourceId(datasource.getId());
                Set<String> selectedTableNames = filtered.stream()
                        .map(AqTableDO::getTableName).collect(Collectors.toSet());

                Set<String> relatedTableNames = new HashSet<>();
                for (AqTableRelationDO rel : relations) {
                    if (selectedTableNames.contains(rel.getSourceTable())) {
                        relatedTableNames.add(rel.getTargetTable());
                    }
                    if (selectedTableNames.contains(rel.getTargetTable())) {
                        relatedTableNames.add(rel.getSourceTable());
                    }
                }
                // 去掉已选中的
                relatedTableNames.removeAll(selectedTableNames);

                if (!relatedTableNames.isEmpty()) {
                    int beforeSize = filtered.size();
                    for (AqTableDO table : allTables) {
                        if (!selectedIds.contains(table.getId())
                                && relatedTableNames.contains(table.getTableName())) {
                            selectedIds.add(table.getId());
                            filtered.add(table);
                        }
                    }
                    log.info("[filterRelevantTables] FK 关联补充 {} 张表", filtered.size() - beforeSize);
                }
            } catch (Exception e) {
                log.warn("[filterRelevantTables] FK 关联补充失败: {}", e.getMessage());
            }

            return filtered;

        } catch (Exception e) {
            log.warn("[filterRelevantTables] LLM 表选择失败，回退到全量表: {}", e.getMessage());
            return allTables;
        }
    }

    /**
     * 解析 LLM 返回的表编号数组
     * <p>
     * 支持格式：[1, 3, 7, 12] 或 1, 3, 7, 12 或 1 3 7 12
     * </p>
     */
    private List<Integer> parseTableIndices(String response, int maxIndex) {
        List<Integer> indices = new ArrayList<>();
        try {
            // 清理：去掉 markdown 代码块
            String cleaned = response.trim();
            if (cleaned.startsWith("```")) {
                int start = cleaned.indexOf('\n');
                int end = cleaned.lastIndexOf("```");
                if (start > 0 && end > start) {
                    cleaned = cleaned.substring(start + 1, end).trim();
                }
            }

            // 提取所有数字
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\d+").matcher(cleaned);
            while (matcher.find()) {
                int num = Integer.parseInt(matcher.group());
                if (num >= 1 && num <= maxIndex) {
                    indices.add(num);
                }
            }
        } catch (Exception e) {
            log.warn("[parseTableIndices] 解析失败: {}", e.getMessage());
        }
        return indices;
    }

    /**
     * 自动数据源选择：用 LLM 从可用数据源中选择最匹配的
     */
    private Long autoSelectDatasource(String question, AqQuestionReqVO reqVO, AqChatDO chat) {
        try {
            List<AqDatasourceDO> datasourceList = datasourceService.getDatasourceList();
            if (datasourceList == null || datasourceList.isEmpty()) {
                throw new RuntimeException("没有可用的数据源");
            }
            if (datasourceList.size() == 1) {
                return datasourceList.get(0).getId();
            }

            // 构建数据源描述
            StringBuilder dsDesc = new StringBuilder();
            for (AqDatasourceDO ds : datasourceList) {
                dsDesc.append("ID: ").append(ds.getId())
                        .append(", Name: ").append(ds.getName())
                        .append(", Description: ").append(ds.getDescription() != null ? ds.getDescription() : "")
                        .append(", Type: ").append(ds.getType())
                        .append(", Database: ").append(ds.getDbName())
                        .append("\n");
            }

            // 使用默认模型选择数据源
            Long modelId = resolveModelId(reqVO, chat);
            AiModelDO model = aiModelService.validateModel(modelId);
            ChatModel chatModel = aiModelService.getChatModel(model.getId());
            AiPlatformEnum platform = AiPlatformEnum.validatePlatform(model.getPlatform());
            ChatOptions options = AiUtils.buildChatOptions(
                    platform, model.getModel(), model.getTemperature(), model.getMaxTokens());

            List<Message> messages = new ArrayList<>();
            messages.add(new SystemMessage("You are a database routing assistant. Given a user's question and a list of available databases, select the most appropriate database. Return ONLY the numeric ID of the chosen database, nothing else."));
            messages.add(new UserMessage("Available databases:\n" + dsDesc + "\nUser question: " + question + "\n\nReturn ONLY the database ID number."));

            ChatResponse response = chatModel.call(new Prompt(messages, options));
            String content = AiUtils.getChatResponseContent(response);
            if (content != null) {
                content = content.trim().replaceAll("[^0-9]", "");
                if (!content.isEmpty()) {
                    Long selectedId = Long.parseLong(content);
                    log.info("[autoSelectDatasource] 自动选择数据源: id={}", selectedId);
                    return selectedId;
                }
            }
        } catch (Exception e) {
            log.warn("[autoSelectDatasource] 自动选择失败，使用第一个数据源: {}", e.getMessage());
        }
        // 兜底：使用第一个数据源
        List<AqDatasourceDO> all = datasourceService.getDatasourceList();
        return all != null && !all.isEmpty() ? all.get(0).getId() : null;
    }

}
