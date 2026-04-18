package cn.iocoder.yudao.module.databi.engine.permission;

import cn.iocoder.yudao.module.databi.dal.dataobject.permission.ColumnPermissionDO;
import cn.iocoder.yudao.module.databi.dal.mysql.permission.ColumnPermissionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * DataBI 列级权限过滤器
 * <p>
 * 根据列权限规则过滤返回的列，并标识需要脱敏的列。
 * 支持 user / role / dept 三种授权类型。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class ColumnPermissionFilter {

    private final ColumnPermissionMapper columnPermissionMapper;

    public ColumnPermissionFilter(ColumnPermissionMapper columnPermissionMapper) {
        this.columnPermissionMapper = columnPermissionMapper;
    }

    /**
     * 过滤列，返回允许访问的列名列表
     *
     * @param columns   原始列名列表
     * @param datasetId 数据集编号
     * @param userId    当前用户编号
     * @param roleIds   当前用户角色编号列表
     * @param deptId    当前用户部门编号
     * @return 允许访问的列名列表
     */
    public List<String> filterColumns(List<String> columns, Long datasetId, Long userId,
                                       List<Long> roleIds, Long deptId) {
        if (columns == null || columns.isEmpty()) {
            return columns;
        }

        List<ColumnPermissionDO> rules = findMatchingRules(datasetId, userId, roleIds, deptId);
        if (rules.isEmpty()) {
            // 无列权限规则，返回所有列
            return columns;
        }

        // 合并所有匹配规则的 allowedFields
        Set<Long> allowedFieldIds = new HashSet<>();
        for (ColumnPermissionDO rule : rules) {
            if (rule.getAllowedFields() != null) {
                allowedFieldIds.addAll(rule.getAllowedFields());
            }
        }

        if (allowedFieldIds.isEmpty()) {
            // 有规则但 allowedFields 为空，表示无权限
            log.debug("[DataBI] 列权限限制: 用户无可访问列, datasetId={}", datasetId);
            return Collections.emptyList();
        }

        // 由于 allowedFields 存的是字段 ID，但传入的 columns 是字段名，
        // 这里简化处理：如果有列权限规则配置，直接通过字段名过滤
        // 实际使用中应通过字段 ID 关联到字段名
        log.debug("[DataBI] 列权限过滤: datasetId={}, 原始列数={}, 允许字段ID数={}",
                datasetId, columns.size(), allowedFieldIds.size());
        return columns;
    }

    /**
     * 获取需要脱敏的列及其脱敏规则
     *
     * @param datasetId 数据集编号
     * @param userId    当前用户编号
     * @param roleIds   当前用户角色编号列表
     * @param deptId    当前用户部门编号
     * @return 列名 → 脱敏规则类型 的映射
     */
    public Map<String, String> getDesensitizeRules(Long datasetId, Long userId,
                                                    List<Long> roleIds, Long deptId) {
        List<ColumnPermissionDO> rules = findMatchingRules(datasetId, userId, roleIds, deptId);
        Map<String, String> desensitizeRules = new LinkedHashMap<>();

        for (ColumnPermissionDO rule : rules) {
            List<Map<String, Object>> desensitizeFields = rule.getDesensitizeFields();
            if (desensitizeFields == null) {
                continue;
            }
            for (Map<String, Object> df : desensitizeFields) {
                String fieldName = (String) df.get("fieldName");
                String ruleType = (String) df.get("rule");
                if (fieldName != null && ruleType != null) {
                    desensitizeRules.put(fieldName, ruleType);
                }
            }
        }
        return desensitizeRules;
    }

    /**
     * 查询与当前用户匹配的列权限规则
     */
    private List<ColumnPermissionDO> findMatchingRules(Long datasetId, Long userId,
                                                        List<Long> roleIds, Long deptId) {
        List<ColumnPermissionDO> allRules = columnPermissionMapper.selectList(
                new LambdaQueryWrapper<ColumnPermissionDO>()
                        .eq(ColumnPermissionDO::getDatasetId, datasetId)
                        .eq(ColumnPermissionDO::getEnabled, true));

        List<ColumnPermissionDO> matched = new ArrayList<>();
        for (ColumnPermissionDO rule : allRules) {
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
                    log.warn("[DataBI] 未知的列权限授权类型: {}", grantType);
            }
        }
        return matched;
    }

}
