package cn.iocoder.yudao.module.databi.engine.permission;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * DataBI 数据脱敏处理器
 * <p>
 * 对查询结果中的敏感列执行数据脱敏（masking），支持手机号、身份证、邮箱、银行卡及自定义规则。
 * 直接修改传入的数据列表（in-place）。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class DesensitizeProcessor {

    /**
     * 对数据执行脱敏处理
     * <p>
     * 根据 desensitizeRules 中的映射（列名 → 规则类型），逐行逐列处理。
     * 规则类型: phone / idcard / email / bankcard / custom
     * <p>
     * 自定义规则 (custom) 格式: "custom:start:end"，如 "custom:3:7" 表示第 3 到第 7 位用 * 替换
     *
     * @param data             查询结果数据，每行为 columnName → value 的 Map，直接在原数据上修改
     * @param desensitizeRules 脱敏规则映射: 列名 → 规则类型
     */
    public void desensitize(List<Map<String, Object>> data, Map<String, String> desensitizeRules) {
        if (data == null || data.isEmpty() || desensitizeRules == null || desensitizeRules.isEmpty()) {
            return;
        }

        for (Map<String, Object> row : data) {
            for (Map.Entry<String, String> entry : desensitizeRules.entrySet()) {
                String column = entry.getKey();
                String rule = entry.getValue();
                Object value = row.get(column);
                if (value == null) {
                    continue;
                }

                String original = value.toString();
                String masked = applyRule(original, rule);
                row.put(column, masked);
            }
        }

        log.debug("[DataBI] 数据脱敏完成: rows={}, rules={}", data.size(), desensitizeRules.size());
    }

    /**
     * 根据规则类型执行脱敏
     */
    private String applyRule(String value, String rule) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        if (rule.startsWith("custom:")) {
            return applyCustomRule(value, rule);
        }

        return switch (rule) {
            case "phone" -> maskPhone(value);
            case "idcard" -> maskIdCard(value);
            case "email" -> maskEmail(value);
            case "bankcard" -> maskBankCard(value);
            default -> {
                log.warn("[DataBI] 未知的脱敏规则: {}", rule);
                yield value;
            }
        };
    }

    /**
     * 手机号脱敏: 138****1234
     */
    private String maskPhone(String value) {
        if (value.length() < 7) {
            return mask(value, 1, value.length() - 1);
        }
        return value.substring(0, 3) + "****" + value.substring(value.length() - 4);
    }

    /**
     * 身份证脱敏: 330***********1234
     */
    private String maskIdCard(String value) {
        if (value.length() <= 7) {
            return mask(value, 1, value.length() - 1);
        }
        int showFront = 3;
        int showBack = 4;
        int maskLen = value.length() - showFront - showBack;
        if (maskLen <= 0) {
            return mask(value, 1, value.length() - 1);
        }
        return value.substring(0, showFront) + "*".repeat(maskLen) + value.substring(value.length() - showBack);
    }

    /**
     * 邮箱脱敏: z**@example.com
     */
    private String maskEmail(String value) {
        int atIndex = value.indexOf('@');
        if (atIndex <= 0) {
            return mask(value, 1, value.length() - 1);
        }
        String localPart = value.substring(0, atIndex);
        String domain = value.substring(atIndex);

        if (localPart.length() <= 1) {
            return localPart + "**" + domain;
        }
        return localPart.charAt(0) + "*".repeat(localPart.length() - 1) + domain;
    }

    /**
     * 银行卡脱敏: 6222 **** **** 1234
     */
    private String maskBankCard(String value) {
        // 移除空格
        String cleaned = value.replace(" ", "");
        if (cleaned.length() <= 8) {
            return mask(cleaned, 2, cleaned.length() - 2);
        }
        String front = cleaned.substring(0, 4);
        String back = cleaned.substring(cleaned.length() - 4);
        int middleLen = cleaned.length() - 8;
        // 每 4 位一组
        StringBuilder masked = new StringBuilder(front);
        for (int i = 0; i < middleLen; i++) {
            if (i % 4 == 0) {
                masked.append(' ');
            }
            masked.append('*');
        }
        masked.append(' ').append(back);
        return masked.toString();
    }

    /**
     * 自定义规则脱敏: "custom:start:end"
     */
    private String applyCustomRule(String value, String rule) {
        try {
            String[] parts = rule.split(":");
            if (parts.length < 3) {
                return value;
            }
            int start = Integer.parseInt(parts[1]);
            int end = Integer.parseInt(parts[2]);
            return mask(value, start, end);
        } catch (NumberFormatException e) {
            log.warn("[DataBI] 自定义脱敏规则格式错误: {}", rule);
            return value;
        }
    }

    /**
     * 通用 mask 方法: 将 [start, end) 位置的字符替换为 *
     */
    private String mask(String value, int start, int end) {
        if (start < 0) {
            start = 0;
        }
        if (end > value.length()) {
            end = value.length();
        }
        if (start >= end || start >= value.length()) {
            return value;
        }

        char[] chars = value.toCharArray();
        for (int i = start; i < end; i++) {
            chars[i] = '*';
        }
        return new String(chars);
    }

}
