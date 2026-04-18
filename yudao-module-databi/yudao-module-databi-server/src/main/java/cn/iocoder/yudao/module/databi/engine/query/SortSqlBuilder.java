package cn.iocoder.yudao.module.databi.engine.query;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 排序 SQL 构建器
 * <p>
 * 将排序配置转换为 SQL ORDER BY 子句
 */
@Component
@Slf4j
public class SortSqlBuilder {

    /**
     * 构建 ORDER BY 子句（不含 ORDER BY 关键字）
     *
     * @param sorts 排序配置列表，每项包含 {fieldId, direction}
     * @return ORDER BY 内容字符串；若无排序返回空字符串
     */
    public String buildOrderBy(List<Map<String, Object>> sorts) {
        if (sorts == null || sorts.isEmpty()) {
            return "";
        }

        List<String> orderParts = new ArrayList<>();
        for (Map<String, Object> sort : sorts) {
            String fieldId = getStringValue(sort, "fieldId");
            String direction = getStringValue(sort, "direction");

            if (fieldId == null || fieldId.isBlank()) {
                log.warn("[DataBI] 排序配置缺少 fieldId: {}", sort);
                continue;
            }

            // 校验并标准化方向
            String dir = normalizeDirection(direction);
            orderParts.add(fieldId + " " + dir);
        }

        if (orderParts.isEmpty()) {
            return "";
        }
        return String.join(", ", orderParts);
    }

    /**
     * 标准化排序方向
     */
    private String normalizeDirection(String direction) {
        if (direction == null || direction.isBlank()) {
            return "ASC"; // 默认升序
        }
        String upper = direction.trim().toUpperCase();
        if ("DESC".equals(upper) || "2".equals(direction.trim())) {
            return "DESC";
        }
        return "ASC";
    }

    /**
     * 安全获取字符串值
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

}
