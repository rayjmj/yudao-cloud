package cn.iocoder.yudao.module.aiquotient.engine.parser;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 从 LLM 响应中提取 JSON 内容
 * LLM 返回的文本可能包含 markdown 代码块、多余文本等，需要精确提取 JSON
 */
@Component
@Slf4j
public class AqJsonExtractor {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 从 LLM 响应中提取 SQL 生成结果
     */
    public SqlGenerationResult extractSqlResult(String llmResponse) {
        String json = extractJsonString(llmResponse);
        if (json == null) {
            log.warn("[extractSqlResult] 无法从 LLM 响应中提取 JSON: {}", truncate(llmResponse));
            return null;
        }
        try {
            JsonNode node = OBJECT_MAPPER.readTree(json);
            SqlGenerationResult result = new SqlGenerationResult();
            result.setSuccess(node.path("success").asBoolean(false));
            result.setSql(node.path("sql").asText(null));
            result.setChartType(node.path("chart-type").asText("table"));
            result.setBrief(node.path("brief").asText(null));
            result.setError(node.path("error").asText(null));

            // 提取 tables 数组
            JsonNode tablesNode = node.path("tables");
            if (tablesNode.isArray()) {
                List<String> tables = OBJECT_MAPPER.convertValue(tablesNode, new TypeReference<>() {});
                result.setTables(tables);
            } else {
                result.setTables(Collections.emptyList());
            }

            return result;
        } catch (Exception e) {
            log.warn("[extractSqlResult] JSON 解析失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 LLM 响应中提取图表配置
     */
    public ChartConfigResult extractChartConfig(String llmResponse) {
        String json = extractJsonString(llmResponse);
        if (json == null) {
            log.warn("[extractChartConfig] 无法从 LLM 响应中提取 JSON");
            return null;
        }
        try {
            JsonNode node = OBJECT_MAPPER.readTree(json);
            ChartConfigResult result = new ChartConfigResult();
            result.setType(node.path("type").asText("table"));
            result.setTitle(node.path("title").asText(""));

            JsonNode axisNode = node.path("axis");
            if (!axisNode.isMissingNode()) {
                ChartConfigResult.Axis axis = new ChartConfigResult.Axis();
                axis.setX(axisNode.path("x").asText(null));
                axis.setY(axisNode.path("y").asText(null));
                axis.setSeries(axisNode.path("series").asText(null));
                result.setAxis(axis);
            }

            JsonNode columnsNode = node.path("columns");
            if (columnsNode.isArray()) {
                List<String> columns = OBJECT_MAPPER.convertValue(columnsNode, new TypeReference<>() {});
                result.setColumns(columns);
            }

            result.setRawJson(json);
            return result;
        } catch (Exception e) {
            log.warn("[extractChartConfig] JSON 解析失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 LLM 响应中提取推荐问题列表
     */
    public List<String> extractRecommendedQuestions(String llmResponse) {
        String json = extractJsonString(llmResponse);
        if (json == null) {
            return Collections.emptyList();
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("[extractRecommendedQuestions] 解析失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * 从文本中提取 JSON 字符串
     * 支持: ```json ... ```, ``` ... ```, 直接 JSON
     */
    public String extractJsonString(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        text = text.trim();

        // 尝试提取 ```json ... ``` 或 ``` ... ``` 代码块
        int jsonBlockStart = text.indexOf("```json");
        if (jsonBlockStart >= 0) {
            int contentStart = text.indexOf('\n', jsonBlockStart);
            if (contentStart >= 0) {
                int blockEnd = text.indexOf("```", contentStart + 1);
                if (blockEnd >= 0) {
                    return text.substring(contentStart + 1, blockEnd).trim();
                }
            }
        }

        int blockStart = text.indexOf("```");
        if (blockStart >= 0) {
            int contentStart = text.indexOf('\n', blockStart);
            if (contentStart >= 0) {
                int blockEnd = text.indexOf("```", contentStart + 1);
                if (blockEnd >= 0) {
                    return text.substring(contentStart + 1, blockEnd).trim();
                }
            }
        }

        // 尝试直接查找 JSON 对象 { ... } 或数组 [ ... ]
        int braceStart = text.indexOf('{');
        int bracketStart = text.indexOf('[');

        if (braceStart >= 0 && (bracketStart < 0 || braceStart < bracketStart)) {
            // 找匹配的 }
            int depth = 0;
            boolean inString = false;
            char prevChar = 0;
            for (int i = braceStart; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '"' && prevChar != '\\') {
                    inString = !inString;
                } else if (!inString) {
                    if (c == '{') depth++;
                    else if (c == '}') {
                        depth--;
                        if (depth == 0) {
                            return text.substring(braceStart, i + 1);
                        }
                    }
                }
                prevChar = c;
            }
        }

        if (bracketStart >= 0) {
            int depth = 0;
            boolean inString = false;
            char prevChar = 0;
            for (int i = bracketStart; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '"' && prevChar != '\\') {
                    inString = !inString;
                } else if (!inString) {
                    if (c == '[') depth++;
                    else if (c == ']') {
                        depth--;
                        if (depth == 0) {
                            return text.substring(bracketStart, i + 1);
                        }
                    }
                }
                prevChar = c;
            }
        }

        return null;
    }

    private String truncate(String text) {
        if (text == null) return "null";
        return text.length() > 200 ? text.substring(0, 200) + "..." : text;
    }

    // ========== 结果类 ==========

    @Data
    public static class SqlGenerationResult {
        private boolean success;
        private String sql;
        private List<String> tables;
        private String chartType;
        private String brief;
        private String error;
    }

    @Data
    public static class ChartConfigResult {
        private String type;
        private String title;
        private Axis axis;
        private List<String> columns;
        private String rawJson;

        @Data
        public static class Axis {
            private String x;
            private String y;
            private String series;
        }
    }

}
