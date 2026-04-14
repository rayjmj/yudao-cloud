package cn.iocoder.yudao.module.crm.service.contract.ai;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.ai.dal.dataobject.model.AiModelDO;
import cn.iocoder.yudao.module.ai.enums.model.AiModelTypeEnum;
import cn.iocoder.yudao.module.ai.enums.model.AiPlatformEnum;
import cn.iocoder.yudao.module.ai.service.model.AiModelService;
import cn.iocoder.yudao.module.ai.util.AiUtils;
import cn.iocoder.yudao.module.crm.dal.dataobject.contract.CrmContractAiReviewDO;
import cn.iocoder.yudao.module.crm.dal.mysql.contract.CrmContractAiReviewMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * CRM 合同 AI 审查 Service 实现类
 *
 * 流式审查流程：
 * 1. 使用 Tika 提取合同文档纯文本
 * 2. 构造审查 Prompt（系统角色设定 + 合同全文）
 * 3. 调用 LLM 流式生成审查报告
 * 4. 审查完成后将结果持久化到 DB
 */
@Service
@Slf4j
public class CrmContractAiReviewServiceImpl implements CrmContractAiReviewService {

    @Resource
    private AiModelService aiModelService;

    @Resource
    private CrmContractAiReviewMapper contractAiReviewMapper;

    /**
     * 系统提示词：指导 LLM 生成合同审查报告
     */
    private static final String SYSTEM_PROMPT = """
            你是一名资深合同审查律师，擅长合同风险识别和条款分析。
            用户将提供一份合同的文本内容，请你进行全面审查，并按以下 Markdown 格式输出审查报告：

            ## 📊 综合评分
            给出 0-100 分的综合评分，格式：**综合评分：XX 分**

            ## 📋 基本信息
            | 项目 | 内容 |
            |------|------|
            | 甲方 | xxx |
            | 乙方 | xxx |
            | 合同金额 | xxx |
            | 合同期限 | xxx |
            | 合同类型 | xxx |
            | 付款方式 | xxx |
            | 签署日期 | xxx |

            ## ⚠️ 风险点
            按风险等级从高到低排列：
            ### 🔴 高风险
            - **涉及条款**：第X条
              - 风险描述：xxx
              - 修改建议：xxx

            ### 🟡 中风险
            - **涉及条款**：第X条
              - 风险描述：xxx
              - 修改建议：xxx

            ### 🟢 低风险
            - **涉及条款**：第X条
              - 风险描述：xxx
              - 修改建议：xxx

            如果某个等级没有风险，可以省略该等级。

            ## ✅ 合规检查
            检查以下常见条款是否存在并合规：
            - ✓/✗ 合同主体条款
            - ✓/✗ 付款条款
            - ✓/✗ 违约责任条款
            - ✓/✗ 保密条款
            - ✓/✗ 不可抗力条款
            - ✓/✗ 争议解决条款
            - ✓/✗ 验收标准条款
            - ✓/✗ 知识产权条款
            - ✓/✗ 终止/解除条款

            ## 💡 修改建议
            列出最重要的 3-5 条修改建议。

            ---
            *以上为 AI 审查参考意见，不构成法律建议，请结合实际情况和专业法律意见做出判断。*

            **注意事项**：
            1. 分析要全面、专业、客观
            2. 风险点要指出具体条款和具体问题
            3. 修改建议要具体可操作
            4. 评分要综合考虑风险数量、严重程度和条款完整性
            """;

    @Override
    public Flux<CommonResult<String>> reviewContractStream(MultipartFile file, Long contractId, Long userId) {
        // 1. 提取文本
        String text = extractText(file);
        if (StrUtil.isBlank(text)) {
            throw new RuntimeException("无法从合同文件中提取文本内容，请确认文件格式正确（支持 PDF/Word）");
        }
        log.info("[reviewContractStream][文件={}, 提取文本长度={}]", file.getOriginalFilename(), text.length());

        // 2. 截断过长文本（保留足够上下文）
        if (text.length() > 30000) {
            text = text.substring(0, 30000);
        }

        // 3. 获取模型
        AiModelDO model = aiModelService.getRequiredDefaultModel(AiModelTypeEnum.CHAT.getType());
        AiPlatformEnum platform = AiPlatformEnum.validatePlatform(model.getPlatform());
        ChatModel chatModel = aiModelService.getChatModel(model.getId());

        // 4. 插入审查记录（状态=审查中）
        CrmContractAiReviewDO reviewDO = CrmContractAiReviewDO.builder()
                .contractId(contractId)
                .fileName(file.getOriginalFilename())
                .status(0) // 审查中
                .userId(userId)
                .platform(platform.getPlatform())
                .model(model.getModel())
                .build();
        contractAiReviewMapper.insert(reviewDO);

        // 5. 构建 Prompt
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM_PROMPT));
        messages.add(new UserMessage("以下是一份合同的文本内容，请进行全面审查并出具审查报告：\n\n" + text));
        ChatOptions options = AiUtils.buildChatOptions(platform, model.getModel(),
                model.getTemperature(), model.getMaxTokens());
        Prompt prompt = new Prompt(messages, options);

        // 6. 流式调用
        Flux<ChatResponse> streamResponse = chatModel.stream(prompt);

        // 7. 流式返回
        StringBuffer contentBuffer = new StringBuffer();
        return streamResponse.map(chunk -> {
            String newContent = chunk.getResult() != null ? chunk.getResult().getOutput().getText() : null;
            newContent = StrUtil.nullToDefault(newContent, "");
            contentBuffer.append(newContent);
            return success(newContent);
        }).doOnComplete(() -> {
            // 审查完成，更新记录
            TenantUtils.executeIgnore(() -> {
                CrmContractAiReviewDO updateDO = new CrmContractAiReviewDO();
                updateDO.setId(reviewDO.getId());
                updateDO.setStatus(1); // 已完成
                updateDO.setReviewContent(contentBuffer.toString());
                updateDO.setOverallScore(extractScore(contentBuffer.toString()));
                contractAiReviewMapper.updateById(updateDO);
            });
            log.info("[reviewContractStream][审查完成, reviewId={}, 内容长度={}]",
                    reviewDO.getId(), contentBuffer.length());
        }).doOnError(throwable -> {
            log.error("[reviewContractStream][审查异常, reviewId={}]", reviewDO.getId(), throwable);
            TenantUtils.executeIgnore(() -> {
                CrmContractAiReviewDO updateDO = new CrmContractAiReviewDO();
                updateDO.setId(reviewDO.getId());
                updateDO.setStatus(2); // 失败
                updateDO.setErrorMessage(throwable.getMessage());
                contractAiReviewMapper.updateById(updateDO);
            });
        }).onErrorResume(error -> Flux.just(error(cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.CONTRACT_AI_REVIEW_STREAM_ERROR)));
    }

    @Override
    public List<CrmContractAiReviewDO> getReviewHistory(Long contractId) {
        return contractAiReviewMapper.selectListByContractId(contractId);
    }

    @Override
    public CrmContractAiReviewDO getReviewDetail(Long reviewId) {
        return contractAiReviewMapper.selectById(reviewId);
    }

    @Override
    public List<CrmContractAiReviewDO> getMyReviewHistory(Long userId) {
        return contractAiReviewMapper.selectListByUserId(userId);
    }

    // ==================== 内部方法 ====================

    /**
     * 使用 Tika 提取文档文本
     */
    private String extractText(MultipartFile file) {
        try {
            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
            TikaDocumentReader reader = new TikaDocumentReader(resource);
            List<Document> documents = reader.get();
            if (documents == null || documents.isEmpty()) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            for (Document doc : documents) {
                if (StrUtil.isNotBlank(doc.getText())) {
                    sb.append(doc.getText()).append("\n");
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            log.error("[extractText][文件文本提取失败: {}]", file.getOriginalFilename(), e);
            throw new RuntimeException("文件内容读取失败: " + e.getMessage());
        }
    }

    /**
     * 从审查报告中提取综合评分
     */
    private Integer extractScore(String content) {
        if (StrUtil.isBlank(content)) {
            return null;
        }
        try {
            // 匹配 "综合评分：XX 分" 或 "综合评分：XX分"
            java.util.regex.Matcher matcher = java.util.regex.Pattern
                    .compile("综合评分[：:](\\s*)(\\d+)(\\s*)分")
                    .matcher(content);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(2));
            }
        } catch (Exception e) {
            log.warn("[extractScore][评分提取失败]", e);
        }
        return null;
    }

}
