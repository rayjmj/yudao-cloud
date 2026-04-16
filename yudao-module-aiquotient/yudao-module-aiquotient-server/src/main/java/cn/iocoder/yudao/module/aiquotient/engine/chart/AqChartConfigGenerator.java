package cn.iocoder.yudao.module.aiquotient.engine.chart;

import cn.iocoder.yudao.module.ai.dal.dataobject.model.AiModelDO;
import cn.iocoder.yudao.module.ai.enums.model.AiPlatformEnum;
import cn.iocoder.yudao.module.ai.service.model.AiModelService;
import cn.iocoder.yudao.module.ai.util.AiUtils;
import cn.iocoder.yudao.module.aiquotient.engine.parser.AqJsonExtractor;
import cn.iocoder.yudao.module.aiquotient.engine.prompt.AqPromptBuilder;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 图表配置生成器
 * 调用 LLM 根据查询结果生成 ECharts 图表配置
 */
@Component
@Slf4j
public class AqChartConfigGenerator {

    @Resource
    private AqPromptBuilder promptBuilder;
    @Resource
    private AqJsonExtractor jsonExtractor;
    @Resource
    private AiModelService aiModelService;

    /**
     * 生成图表配置
     *
     * @param modelDO     AI 模型
     * @param question    用户问题
     * @param sql         SQL 语句
     * @param columns     查询结果列名
     * @param chartType   建议的图表类型
     * @return 图表配置结果，null 表示生成失败
     */
    public AqJsonExtractor.ChartConfigResult generateChartConfig(
            AiModelDO modelDO, String question, String sql,
            List<String> columns, String chartType) {
        try {
            // 1. 构建 Prompt
            List<Message> messages = promptBuilder.buildChartConfigMessages(question, sql, columns, chartType);

            // 2. 获取 ChatModel
            ChatModel chatModel = aiModelService.getChatModel(modelDO.getId());
            AiPlatformEnum platform = AiPlatformEnum.validatePlatform(modelDO.getPlatform());
            ChatOptions options = AiUtils.buildChatOptions(platform, modelDO.getModel(),
                    modelDO.getTemperature(), modelDO.getMaxTokens());

            // 3. 调用 LLM
            long startTime = System.currentTimeMillis();
            ChatResponse response = chatModel.call(new Prompt(messages, options));
            long duration = System.currentTimeMillis() - startTime;

            String content = AiUtils.getChatResponseContent(response);
            log.info("[generateChartConfig] LLM 返回图表配置, duration={}ms, contentLength={}",
                    duration, content != null ? content.length() : 0);

            // 4. 解析结果
            if (content == null || content.isBlank()) {
                log.warn("[generateChartConfig] LLM 返回空内容");
                return null;
            }
            return jsonExtractor.extractChartConfig(content);
        } catch (Exception e) {
            log.error("[generateChartConfig] 图表配置生成失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 生成推荐问题
     *
     * @param modelDO   AI 模型
     * @param question  用户问题
     * @param mSchema   数据库 M-Schema
     * @return 推荐问题列表
     */
    public List<String> generateRecommendedQuestions(
            AiModelDO modelDO, String question, String mSchema) {
        try {
            List<Message> messages = promptBuilder.buildGuessMessages(question, mSchema);

            ChatModel chatModel = aiModelService.getChatModel(modelDO.getId());
            AiPlatformEnum platform = AiPlatformEnum.validatePlatform(modelDO.getPlatform());
            ChatOptions options = AiUtils.buildChatOptions(platform, modelDO.getModel(),
                    modelDO.getTemperature(), modelDO.getMaxTokens());

            ChatResponse response = chatModel.call(new Prompt(messages, options));
            String content = AiUtils.getChatResponseContent(response);

            if (content == null || content.isBlank()) {
                return List.of();
            }
            return jsonExtractor.extractRecommendedQuestions(content);
        } catch (Exception e) {
            log.error("[generateRecommendedQuestions] 推荐问题生成失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

}
