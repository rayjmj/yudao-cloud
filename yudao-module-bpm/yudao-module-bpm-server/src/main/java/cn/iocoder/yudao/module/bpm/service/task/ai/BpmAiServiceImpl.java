package cn.iocoder.yudao.module.bpm.service.task.ai;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ai.dal.dataobject.model.AiModelDO;
import cn.iocoder.yudao.module.ai.enums.model.AiModelTypeEnum;
import cn.iocoder.yudao.module.ai.enums.model.AiPlatformEnum;
import cn.iocoder.yudao.module.ai.service.model.AiModelService;
import cn.iocoder.yudao.module.ai.util.AiUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.task.vo.ai.BpmAiAnalysisReqVO;
import cn.iocoder.yudao.module.bpm.framework.flowable.core.util.FlowableUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.HistoryService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * BPM AI 审批辅助 Service 实现类
 *
 * 参考 AiWriteServiceImpl 的 SSE 流式模式：
 * 1. 获取流程实例表单数据 + 历史审批记录
 * 2. 构造 Prompt（系统角色设定 + 审批上下文）
 * 3. 调用 LLM 流式生成分析结果
 * 4. 流式返回 Markdown 格式的审批建议
 */
@Service
@Slf4j
public class BpmAiServiceImpl implements BpmAiService {

    @Resource
    private AiModelService aiModelService;

    @Resource
    private HistoryService historyService;

    /**
     * 系统提示词：指导 LLM 生成审批分析报告
     */
    private static final String SYSTEM_PROMPT = """
            你是一个专业的企业审批辅助助手。你将收到一份待审批的流程信息，包括表单数据和历史审批记录。
            请你分析后，按以下 Markdown 格式输出审批建议：

            ## 📋 申请摘要
            用一句话概括本次申请的核心内容。

            ## ⚠️ 风险提示
            列出可能的风险点或需要注意的地方（如果没有风险，可以说明"未发现明显风险"）：
            - 【高/中/低】风险描述
            - ...

            ## ✅ 审批建议
            **建议操作**：通过 / 有条件通过 / 驳回
            **理由**：说明建议的理由

            ## 💬 参考意见
            生成一段可以直接填入审批意见框的文字，语气专业、简洁。

            ---
            *以上为 AI 参考建议，请以实际情况为准。*

            **注意事项**：
            1. 分析要客观、专业
            2. 风险提示要具体，指出异常数值、缺失项等
            3. 建议要有理有据
            4. 参考意见要可以直接使用，控制在 50 字以内
            5. 不要生成与审批无关的内容
            """;

    @Override
    public Flux<CommonResult<String>> analyzeApprovalStream(BpmAiAnalysisReqVO reqVO, Long userId) {
        // 1. 获取模型
        AiModelDO model = aiModelService.getRequiredDefaultModel(AiModelTypeEnum.CHAT.getType());
        AiPlatformEnum platform = AiPlatformEnum.validatePlatform(model.getPlatform());
        ChatModel chatModel = aiModelService.getChatModel(model.getId());

        // 2. 构建审批上下文
        String approvalContext = buildApprovalContext(reqVO);

        // 3. 构建 Prompt
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM_PROMPT));
        messages.add(new UserMessage(approvalContext));
        ChatOptions options = AiUtils.buildChatOptions(platform, model.getModel(),
                model.getTemperature(), model.getMaxTokens());
        Prompt prompt = new Prompt(messages, options);

        // 4. 流式调用
        Flux<ChatResponse> streamResponse = chatModel.stream(prompt);

        // 5. 流式返回
        StringBuffer contentBuffer = new StringBuffer();
        return streamResponse.map(chunk -> {
            String newContent = chunk.getResult() != null ? chunk.getResult().getOutput().getText() : null;
            newContent = StrUtil.nullToDefault(newContent, "");
            contentBuffer.append(newContent);
            return success(newContent);
        }).doOnComplete(() -> {
            log.info("[analyzeApprovalStream][流程实例={}, 分析完成, 内容长度={}]",
                    reqVO.getProcessInstanceId(), contentBuffer.length());
        }).doOnError(throwable -> {
            log.error("[analyzeApprovalStream][流程实例={} 发生异常]", reqVO.getProcessInstanceId(), throwable);
        }).onErrorResume(error -> Flux.just(error(cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.AI_ANALYSIS_STREAM_ERROR)));
    }

    /**
     * 构建审批上下文信息
     */
    private String buildApprovalContext(BpmAiAnalysisReqVO reqVO) {
        StringBuilder context = new StringBuilder();

        // 1. 基本信息
        context.append("## 流程信息\n");

        // 1.1 获取流程实例
        HistoricProcessInstance processInstance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(reqVO.getProcessInstanceId())
                .includeProcessVariables()
                .singleResult();

        if (processInstance != null) {
            context.append("- 流程名称：").append(processInstance.getProcessDefinitionName()).append("\n");
            context.append("- 发起时间：").append(processInstance.getStartTime()).append("\n");
        }

        // 2. 表单数据
        context.append("\n## 表单数据\n");
        Map<String, Object> formData = reqVO.getFormData();
        if (formData != null && !formData.isEmpty()) {
            formData.forEach((key, value) -> {
                if (value != null) {
                    context.append("- ").append(key).append("：").append(value).append("\n");
                }
            });
        } else if (processInstance != null && processInstance.getProcessVariables() != null) {
            // 如果前端没传表单数据，从流程变量中获取
            Map<String, Object> variables = processInstance.getProcessVariables();
            variables.forEach((key, value) -> {
                // 过滤系统变量
                if (!key.startsWith("PROCESS_") && !key.startsWith("TASK_") && value != null) {
                    context.append("- ").append(key).append("：").append(value).append("\n");
                }
            });
        }

        // 3. 历史审批记录
        context.append("\n## 历史审批记录\n");
        List<HistoricTaskInstance> historicTasks = historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(reqVO.getProcessInstanceId())
                .includeTaskLocalVariables()
                .orderByHistoricTaskInstanceStartTime().asc()
                .list();

        if (CollUtil.isNotEmpty(historicTasks)) {
            for (HistoricTaskInstance task : historicTasks) {
                context.append("- 节点：").append(task.getName());
                if (task.getEndTime() != null) {
                    // 已完成的任务
                    Integer taskStatus = FlowableUtils.getTaskStatus(task);
                    String taskReason = FlowableUtils.getTaskReason(task);
                    context.append("，状态：").append(taskStatus != null ? taskStatus : "未知");
                    if (StrUtil.isNotBlank(taskReason)) {
                        context.append("，意见：").append(taskReason);
                    }
                    context.append("，完成时间：").append(task.getEndTime());
                } else {
                    context.append("，状态：待审批");
                }
                context.append("\n");
            }
        } else {
            context.append("暂无历史审批记录\n");
        }

        return context.toString();
    }

}
