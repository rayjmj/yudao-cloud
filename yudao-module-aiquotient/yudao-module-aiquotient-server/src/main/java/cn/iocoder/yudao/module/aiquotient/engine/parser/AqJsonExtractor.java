package cn.iocoder.yudao.module.aiquotient.engine.parser;

import cn.iocoder.yudao.module.aiquotient.engine.dsl.AqDslSpec;
import cn.iocoder.yudao.module.aiquotient.engine.dsl.AqDslSpec.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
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
     * 从 LLM 响应中提取 DSL 结果
     * <p>
     * 将 LLM 返回的 JSON 文本解析为 {@link AqDslSpec} 结构化 DSL。
     * </p>
     *
     * @param llmResponse LLM 原始响应文本
     * @return DSL 规范对象，解析失败时返回 null
     */
    public AqDslSpec extractDslResult(String llmResponse) {
        String json = extractJsonString(llmResponse);
        if (json == null) {
            log.warn("[extractDslResult] 无法从 LLM 响应中提取 JSON: {}", truncate(llmResponse));
            return null;
        }
        try {
            JsonNode node = OBJECT_MAPPER.readTree(json);
            AqDslSpec dsl = new AqDslSpec();

            // 基础字段
            dsl.setSuccess(node.path("success").asBoolean(true));
            dsl.setError(node.path("error").asText(null));
            dsl.setSource(node.path("source").asText(null));
            dsl.setMode(node.path("mode").asText("aggregate"));
            dsl.setChartType(node.path("chart_type").asText(
                    node.path("chartType").asText(
                            node.path("chart-type").asText("table"))));
            dsl.setBrief(node.path("brief").asText(null));
            dsl.setLimit(node.path("limit").isNumber() ? node.path("limit").asInt() : null);

            // Clarify（澄清选项）
            JsonNode clarifyNode = node.path("clarify");
            if (!clarifyNode.isMissingNode() && !clarifyNode.isNull()) {
                AqDslSpec.ClarifySpec clarify = new AqDslSpec.ClarifySpec();
                clarify.setQuestion(clarifyNode.path("question").asText(null));
                JsonNode optionsNode = clarifyNode.path("options");
                if (optionsNode.isArray()) {
                    List<String> options = OBJECT_MAPPER.convertValue(optionsNode, new TypeReference<>() {});
                    clarify.setOptions(options);
                }
                dsl.setClarify(clarify);
            }

            // JOINs
            JsonNode joinsNode = node.path("joins");
            if (joinsNode.isArray() && !joinsNode.isEmpty()) {
                List<JoinSpec> joins = new ArrayList<>();
                for (JsonNode joinNode : joinsNode) {
                    JoinSpec join = new JoinSpec();
                    join.setTable(joinNode.path("table").asText(null));
                    join.setLeftField(joinNode.path("leftField").asText(null));
                    join.setRightField(joinNode.path("rightField").asText(null));
                    join.setType(joinNode.path("type").asText("LEFT"));
                    joins.add(join);
                }
                dsl.setJoins(joins);
            }

            // Dimensions
            JsonNode dimsNode = node.path("dimensions");
            if (dimsNode.isArray()) {
                List<String> dims = OBJECT_MAPPER.convertValue(dimsNode, new TypeReference<>() {});
                dsl.setDimensions(dims);
            }

            // Measures
            JsonNode measuresNode = node.path("measures");
            if (measuresNode.isArray() && !measuresNode.isEmpty()) {
                List<MeasureSpec> measures = new ArrayList<>();
                for (JsonNode mNode : measuresNode) {
                    MeasureSpec m = new MeasureSpec();
                    m.setField(mNode.path("field").asText(null));
                    m.setAgg(mNode.path("agg").asText("SUM"));
                    m.setAlias(mNode.path("alias").asText(null));
                    measures.add(m);
                }
                dsl.setMeasures(measures);
            }

            // Detail fields
            JsonNode detailNode = node.path("detailFields");
            if (detailNode.isArray()) {
                List<String> details = OBJECT_MAPPER.convertValue(detailNode, new TypeReference<>() {});
                dsl.setDetailFields(details);
            }

            // Filters
            dsl.setFilters(parseFilterSpecs(node.path("filters")));

            // Having
            dsl.setHaving(parseFilterSpecs(node.path("having")));

            // Sort
            JsonNode sortNode = node.path("sort");
            if (sortNode.isArray() && !sortNode.isEmpty()) {
                List<SortSpec> sorts = new ArrayList<>();
                for (JsonNode sNode : sortNode) {
                    SortSpec s = new SortSpec();
                    s.setField(sNode.path("field").asText(null));
                    s.setOrder(sNode.path("order").asText("ASC"));
                    sorts.add(s);
                }
                dsl.setSort(sorts);
            }

            return dsl;
        } catch (Exception e) {
            log.warn("[extractDslResult] DSL JSON 解析失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 解析过滤条件数组
     */
    private List<FilterSpec> parseFilterSpecs(JsonNode arrayNode) {
        if (arrayNode == null || !arrayNode.isArray() || arrayNode.isEmpty()) {
            return null;
        }
        List<FilterSpec> filters = new ArrayList<>();
        for (JsonNode fNode : arrayNode) {
            FilterSpec f = new FilterSpec();
            f.setField(fNode.path("field").asText(null));
            f.setOp(fNode.path("op").asText("="));
            // value 可以是字符串、数字或数组
            JsonNode valueNode = fNode.path("value");
            if (valueNode.isArray()) {
                List<Object> values = new ArrayList<>();
                for (JsonNode v : valueNode) {
                    if (v.isNumber()) {
                        values.add(v.numberValue());
                    } else {
                        values.add(v.asText());
                    }
                }
                f.setValue(values);
            } else if (valueNode.isNumber()) {
                f.setValue(valueNode.numberValue());
            } else if (!valueNode.isMissingNode() && !valueNode.isNull()) {
                f.setValue(valueNode.asText());
            }
            filters.add(f);
        }
        return filters;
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
