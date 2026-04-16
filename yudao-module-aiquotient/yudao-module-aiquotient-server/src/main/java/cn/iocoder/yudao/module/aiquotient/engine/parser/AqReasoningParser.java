package cn.iocoder.yudao.module.aiquotient.engine.parser;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 推理模型内容解析器
 * 支持解析 DeepSeek R1, QwQ 等推理模型的 <think>...</think> 标签
 * 以及 additional_kwargs.reasoning_content 字段
 */
@Component
public class AqReasoningParser {

    private static final Pattern THINK_PATTERN = Pattern.compile(
            "<think>(.*?)</think>", Pattern.DOTALL);

    /**
     * 从 LLM 输出中分离推理过程和正式回答
     *
     * @param llmOutput 原始 LLM 输出
     * @return 分离后的结果
     */
    public ParsedContent parse(String llmOutput) {
        if (llmOutput == null || llmOutput.isBlank()) {
            return new ParsedContent("", "");
        }

        StringBuilder reasoning = new StringBuilder();
        String content = llmOutput;

        // 提取所有 <think>...</think> 块
        Matcher matcher = THINK_PATTERN.matcher(content);
        while (matcher.find()) {
            if (reasoning.length() > 0) {
                reasoning.append("\n");
            }
            reasoning.append(matcher.group(1).trim());
        }

        // 移除 <think> 标签后的内容就是正式回答
        content = THINK_PATTERN.matcher(content).replaceAll("").trim();

        return new ParsedContent(reasoning.toString(), content);
    }

    /**
     * 从 ChatResponse 的 metadata/additional_kwargs 中提取推理内容
     * DeepSeek R1 等模型通过 metadata 传递推理过程
     *
     * @param metadata 响应元数据
     * @return 推理内容，没有则返回 null
     */
    public String extractReasoningFromMetadata(Map<String, Object> metadata) {
        if (metadata == null) {
            return null;
        }
        // DeepSeek R1 style
        Object reasoningContent = metadata.get("reasoning_content");
        if (reasoningContent instanceof String s && !s.isBlank()) {
            return s;
        }
        // additional_kwargs 嵌套
        Object additionalKwargs = metadata.get("additional_kwargs");
        if (additionalKwargs instanceof Map<?, ?> kwargs) {
            Object nested = kwargs.get("reasoning_content");
            if (nested instanceof String s && !s.isBlank()) {
                return s;
            }
        }
        return null;
    }

    @Data
    public static class ParsedContent {
        private final String reasoningContent;
        private final String answerContent;
    }

}
