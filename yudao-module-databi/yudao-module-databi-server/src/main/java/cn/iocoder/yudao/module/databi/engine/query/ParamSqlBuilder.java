package cn.iocoder.yudao.module.databi.engine.query;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SQL 参数替换构建器
 * <p>
 * 处理 SQL 中的 ${param_name} 占位符，替换为运行时参数值或默认值
 */
@Component
@Slf4j
public class ParamSqlBuilder {

    /**
     * 匹配 ${param_name} 占位符的正则
     */
    private static final Pattern PARAM_PATTERN = Pattern.compile("\\$\\{(\\w+)}");

    /**
     * 替换 SQL 中的参数占位符
     *
     * @param sql           原始 SQL，包含 ${param_name} 占位符
     * @param paramDefs     参数定义列表，每项包含 {name, type, defaultValue}
     * @param runtimeValues 运行时参数值，key 为参数名
     * @return 替换后的 SQL
     * @throws IllegalArgumentException 如果有未解析的参数
     */
    public String replaceParams(String sql, List<Map<String, Object>> paramDefs,
                                Map<String, Object> runtimeValues) {
        if (sql == null || sql.isBlank()) {
            return sql;
        }

        List<Map<String, Object>> defs = paramDefs != null ? paramDefs : Collections.emptyList();
        Map<String, Object> values = runtimeValues != null ? runtimeValues : Collections.emptyMap();

        // 1. 找出所有占位符
        Matcher matcher = PARAM_PATTERN.matcher(sql);
        Set<String> unresolvedParams = new HashSet<>();
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String paramName = matcher.group(1);

            // 2. 优先使用运行时值
            Object value = values.get(paramName);

            // 3. 降级使用参数定义中的 defaultValue
            if (value == null) {
                value = findDefaultValue(defs, paramName);
            }

            if (value == null) {
                unresolvedParams.add(paramName);
                continue; // 保留占位符，最后统一报错
            }

            // 4. SQL 转义后替换
            String escaped = escapeValue(value);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(escaped));
        }
        matcher.appendTail(sb);

        // 5. 校验所有参数均已解析
        if (!unresolvedParams.isEmpty()) {
            throw new IllegalArgumentException("SQL 参数未解析: " + unresolvedParams);
        }

        String result = sb.toString();
        log.debug("[DataBI] SQL 参数替换完成, 原始参数数量={}", defs.size());
        return result;
    }

    /**
     * 从参数定义列表中查找默认值
     */
    private Object findDefaultValue(List<Map<String, Object>> paramDefs, String paramName) {
        for (Map<String, Object> def : paramDefs) {
            Object name = def.get("name");
            if (name != null && name.toString().equals(paramName)) {
                return def.get("defaultValue");
            }
        }
        return null;
    }

    /**
     * SQL 安全转义
     * <p>
     * 对字符串值进行单引号包裹和内部单引号转义，防止 SQL 注入。
     * 数值类型直接返回字符串形式。
     */
    private String escapeValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        if (value instanceof Boolean) {
            return ((Boolean) value) ? "1" : "0";
        }
        // 字符串类型：转义单引号，用单引号包裹
        String strVal = value.toString();
        strVal = strVal.replace("\\", "\\\\")   // 转义反斜杠
                       .replace("'", "''")       // 转义单引号
                       .replace("\r", "")         // 移除回车
                       .replace("\n", " ");       // 换行替换为空格
        return "'" + strVal + "'";
    }

}
