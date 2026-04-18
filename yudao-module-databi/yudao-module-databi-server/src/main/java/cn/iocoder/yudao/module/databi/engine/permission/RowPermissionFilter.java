package cn.iocoder.yudao.module.databi.engine.permission;

import cn.iocoder.yudao.module.databi.dal.dataobject.permission.RowPermissionDO;
import cn.iocoder.yudao.module.databi.dal.mysql.permission.RowPermissionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * DataBI 行级权限过滤器
 * <p>
 * 根据行权限规则，向 SQL 注入额外的 WHERE 条件以实现行级数据权限控制。
 * 支持 user / role / dept 三种授权类型。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class RowPermissionFilter {

    private final RowPermissionMapper rowPermissionMapper;

    public RowPermissionFilter(RowPermissionMapper rowPermissionMapper) {
        this.rowPermissionMapper = rowPermissionMapper;
    }

    /**
     * 向 SQL 注入行级过滤条件
     *
     * @param sql       原始 SQL
     * @param datasetId 数据集编号
     * @param userId    当前用户编号
     * @param roleIds   当前用户角色编号列表
     * @param deptId    当前用户部门编号
     * @return 注入行过滤条件后的 SQL
     */
    public String injectRowFilter(String sql, Long datasetId, Long userId, List<Long> roleIds, Long deptId) {
        if (sql == null || sql.isBlank()) {
            return sql;
        }

        // 查询匹配的行权限规则
        List<RowPermissionDO> rules = findMatchingRules(datasetId, userId, roleIds, deptId);
        if (rules.isEmpty()) {
            return sql;
        }

        // 构建额外 WHERE 条件
        List<String> conditions = new ArrayList<>();
        for (RowPermissionDO rule : rules) {
            List<Map<String, Object>> filterRules = rule.getFilterRules();
            if (filterRules == null || filterRules.isEmpty()) {
                continue;
            }

            List<String> ruleConditions = new ArrayList<>();
            for (Map<String, Object> filter : filterRules) {
                String field = (String) filter.get("field");
                String operator = (String) filter.get("operator");
                Object value = filter.get("value");
                if (field == null || operator == null) {
                    continue;
                }

                String condition = buildCondition(field, operator, value);
                if (condition != null) {
                    ruleConditions.add(condition);
                }
            }

            if (!ruleConditions.isEmpty()) {
                // 同一条规则内的条件用 AND 连接
                conditions.add("(" + String.join(" AND ", ruleConditions) + ")");
            }
        }

        if (conditions.isEmpty()) {
            return sql;
        }

        // 多条规则之间用 OR 连接（任一规则匹配即可访问）
        String filterClause = String.join(" OR ", conditions);

        // 包装原始 SQL
        String wrappedSql = "SELECT * FROM (" + sql.trim().replaceAll(";$", "") + ") AS _row_filtered WHERE " + filterClause;
        log.debug("[DataBI] 注入行权限过滤: datasetId={}, conditions={}", datasetId, conditions.size());
        return wrappedSql;
    }

    /**
     * 查询与当前用户匹配的行权限规则
     */
    private List<RowPermissionDO> findMatchingRules(Long datasetId, Long userId, List<Long> roleIds, Long deptId) {
        List<RowPermissionDO> allRules = rowPermissionMapper.selectList(
                new LambdaQueryWrapper<RowPermissionDO>()
                        .eq(RowPermissionDO::getDatasetId, datasetId)
                        .eq(RowPermissionDO::getEnabled, true));

        List<RowPermissionDO> matched = new ArrayList<>();
        for (RowPermissionDO rule : allRules) {
            String grantType = rule.getGrantType();
            Long grantId = rule.getGrantId();

            switch (grantType) {
                case "user":
                    if (Objects.equals(grantId, userId)) {
                        matched.add(rule);
                    }
                    break;
                case "role":
                    if (roleIds != null && roleIds.contains(grantId)) {
                        matched.add(rule);
                    }
                    break;
                case "dept":
                    if (Objects.equals(grantId, deptId)) {
                        matched.add(rule);
                    }
                    break;
                default:
                    log.warn("[DataBI] 未知的行权限授权类型: {}", grantType);
            }
        }
        return matched;
    }

    /**
     * 根据操作符构建单个 WHERE 条件
     */
    @SuppressWarnings("unchecked")
    private String buildCondition(String field, String operator, Object value) {
        String quotedField = "`" + field + "`";
        switch (operator) {
            case "eq":
                return quotedField + " = " + quoteValue(value);
            case "ne":
                return quotedField + " != " + quoteValue(value);
            case "gt":
                return quotedField + " > " + quoteValue(value);
            case "gte":
                return quotedField + " >= " + quoteValue(value);
            case "lt":
                return quotedField + " < " + quoteValue(value);
            case "lte":
                return quotedField + " <= " + quoteValue(value);
            case "in":
                if (value instanceof List) {
                    String inValues = ((List<Object>) value).stream()
                            .map(this::quoteValue)
                            .collect(Collectors.joining(", "));
                    return quotedField + " IN (" + inValues + ")";
                }
                return quotedField + " = " + quoteValue(value);
            case "not_in":
                if (value instanceof List) {
                    String notInValues = ((List<Object>) value).stream()
                            .map(this::quoteValue)
                            .collect(Collectors.joining(", "));
                    return quotedField + " NOT IN (" + notInValues + ")";
                }
                return quotedField + " != " + quoteValue(value);
            case "like":
                return quotedField + " LIKE " + quoteValue("%" + value + "%");
            case "is_null":
                return quotedField + " IS NULL";
            case "is_not_null":
                return quotedField + " IS NOT NULL";
            default:
                log.warn("[DataBI] 未知的过滤操作符: {}", operator);
                return null;
        }
    }

    /**
     * 值引用（防注入）
     */
    private String quoteValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        // 字符串类型：转义单引号
        String str = value.toString().replace("'", "''");
        return "'" + str + "'";
    }

}
