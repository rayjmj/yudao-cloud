package cn.iocoder.yudao.module.aiquotient.engine.schema;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqFieldDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableRelationDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.view.AqViewDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqFieldMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqTableMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqTableRelationMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.view.AqViewMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * M-Schema 格式生成器
 * 将数据源的表/字段/关系信息构建为紧凑的 M-Schema 格式文本，供 LLM 使用
 *
 * M-Schema 格式示例：
 * <pre>
 * 【DB_ID】 my_database
 * 【Schema】
 * # Table: orders, 订单表
 * [
 * (order_id:bigint, 订单ID),
 * (user_id:bigint, 用户ID),
 * (amount:decimal, 订单金额),
 * ]
 * # Table: users, 用户表
 * [
 * (id:bigint, 用户ID),
 * (name:varchar, 用户名),
 * ]
 * 【Foreign keys】
 * orders.user_id=users.id
 * </pre>
 */
@Component
public class AqMSchemaBuilder {

    @Resource
    private AqTableMapper tableMapper;
    @Resource
    private AqFieldMapper fieldMapper;
    @Resource
    private AqTableRelationMapper tableRelationMapper;

    @Resource
    private AqViewMapper viewMapper;

    private static final ObjectMapper VIEW_OBJECT_MAPPER = new ObjectMapper();

    /**
     * 为指定数据源构建完整的 M-Schema
     *
     * @param datasource 数据源
     * @return M-Schema 格式文本
     */
    public String buildMSchema(AqDatasourceDO datasource) {
        List<AqTableDO> tables = tableMapper.selectCheckedByDatasourceId(datasource.getId());
        return buildMSchema(datasource, tables);
    }

    /**
     * 为指定的表列表构建 M-Schema
     *
     * @param datasource 数据源
     * @param tables     表列表（已筛选）
     * @return M-Schema 格式文本
     */
    public String buildMSchema(AqDatasourceDO datasource, List<AqTableDO> tables) {
        if (tables == null || tables.isEmpty()) {
            return "";
        }

        // 获取所有字段，按 tableId 分组
        List<Long> tableIds = tables.stream().map(AqTableDO::getId).collect(Collectors.toList());
        List<AqFieldDO> allFields = fieldMapper.selectListByDatasourceId(datasource.getId());
        Map<Long, List<AqFieldDO>> fieldsByTable = allFields.stream()
                .filter(f -> tableIds.contains(f.getTableId()) && Boolean.TRUE.equals(f.getChecked()))
                .collect(Collectors.groupingBy(AqFieldDO::getTableId));

        // 获取外键关系
        List<AqTableRelationDO> relations = tableRelationMapper.selectListByDatasourceId(datasource.getId());

        StringBuilder sb = new StringBuilder();

        // DB_ID
        sb.append("【DB_ID】 ").append(datasource.getDbName()).append("\n");

        // Schema 段
        sb.append("【Schema】\n");
        for (AqTableDO table : tables) {
            String comment = getEffectiveComment(table.getCustomComment(), table.getTableComment());
            sb.append("# Table: ").append(table.getTableName());
            if (comment != null && !comment.isEmpty()) {
                sb.append(", ").append(comment);
            }
            sb.append("\n[\n");

            List<AqFieldDO> fields = fieldsByTable.get(table.getId());
            if (fields != null) {
                for (int i = 0; i < fields.size(); i++) {
                    AqFieldDO field = fields.get(i);
                    String fieldComment = getEffectiveComment(field.getCustomComment(), field.getFieldComment());
                    sb.append("(").append(field.getFieldName())
                            .append(":").append(field.getFieldType());
                    if (fieldComment != null && !fieldComment.isEmpty()) {
                        sb.append(", ").append(fieldComment);
                    }
                    if (field.getEnumValues() != null && !field.getEnumValues().isEmpty()) {
                        sb.append(", 枚举值[").append(field.getEnumValues()).append("]");
                    }
                    sb.append(")");
                    if (i < fields.size() - 1) {
                        sb.append(",");
                    }
                    sb.append("\n");
                }
            }
            sb.append("]\n");
        }

        // Foreign keys 段
        if (relations != null && !relations.isEmpty()) {
            sb.append("【Foreign keys】\n");
            for (AqTableRelationDO relation : relations) {
                sb.append(relation.getSourceTable()).append(".")
                        .append(relation.getSourceField()).append("=")
                        .append(relation.getTargetTable()).append(".")
                        .append(relation.getTargetField()).append("\n");
            }
        }

        // Virtual Views 段
        try {
            List<AqViewDO> views = viewMapper.selectListByDatasourceId(datasource.getId());
            if (views != null && !views.isEmpty()) {
                sb.append("【Virtual Views】\n");
                for (AqViewDO view : views) {
                    sb.append("# View: ").append(view.getViewName());
                    if (view.getViewComment() != null && !view.getViewComment().isEmpty()) {
                        sb.append(", ").append(view.getViewComment());
                    }
                    sb.append("\n");
                    // Parse columns JSON
                    if (view.getColumns() != null && !view.getColumns().isBlank()) {
                        try {
                            List<java.util.Map<String, String>> cols = VIEW_OBJECT_MAPPER.readValue(
                                    view.getColumns(), new TypeReference<>() {});
                            sb.append("[\n");
                            for (int i = 0; i < cols.size(); i++) {
                                java.util.Map<String, String> col = cols.get(i);
                                sb.append("(").append(col.getOrDefault("name", ""))
                                        .append(":").append(col.getOrDefault("type", "varchar"));
                                String comment = col.getOrDefault("comment", "");
                                if (!comment.isEmpty()) {
                                    sb.append(", ").append(comment);
                                }
                                sb.append(")");
                                if (i < cols.size() - 1) sb.append(",");
                                sb.append("\n");
                            }
                            sb.append("]\n");
                        } catch (Exception e) {
                            sb.append("[columns parse error]\n");
                        }
                    }
                    sb.append("Defined by SQL: ").append(view.getViewSql()).append("\n\n");
                }
            }
        } catch (Exception e) {
            // viewMapper might not exist in some configurations
        }

        return sb.toString();
    }

    /**
     * 为指定的表列表构建紧凑 M-Schema（仅表名 + 注释 + 字段名列表，无字段类型和注释）
     * <p>
     * 用于"单次 LLM 调用"优化场景：将全部表的精简 Schema 传入，
     * 让 LLM 同时完成表选择和 DSL 生成，避免两次串行 LLM 调用。
     * </p>
     * <p>
     * 压缩策略：
     * <ul>
     *   <li>每张表仅一行：表名 + 注释 + 字段名列表</li>
     *   <li>跳过框架审计字段（creator, updater, deleted, tenant_id）</li>
     *   <li>每张表最多显示 15 个字段，超出用 ... 标记</li>
     * </ul>
     * </p>
     *
     * @param datasource 数据源
     * @param tables     表列表
     * @return 紧凑 M-Schema 文本
     */
    public String buildCompactMSchema(AqDatasourceDO datasource, List<AqTableDO> tables) {
        if (tables == null || tables.isEmpty()) {
            return "";
        }

        // 获取所有字段，按 tableId 分组
        List<Long> tableIds = tables.stream().map(AqTableDO::getId).collect(Collectors.toList());
        List<AqFieldDO> allFields = fieldMapper.selectListByDatasourceId(datasource.getId());
        Map<Long, List<AqFieldDO>> fieldsByTable = allFields.stream()
                .filter(f -> tableIds.contains(f.getTableId()) && Boolean.TRUE.equals(f.getChecked()))
                .collect(Collectors.groupingBy(AqFieldDO::getTableId));

        // 获取外键关系
        List<AqTableRelationDO> relations = tableRelationMapper.selectListByDatasourceId(datasource.getId());

        StringBuilder sb = new StringBuilder();

        // DB_ID
        sb.append("【DB_ID】 ").append(datasource.getDbName()).append("\n");

        // Schema 段：每张表一行
        sb.append("【Schema】\n");
        for (AqTableDO table : tables) {
            String comment = getEffectiveComment(table.getCustomComment(), table.getTableComment());
            sb.append("# ").append(table.getTableName());
            if (comment != null && !comment.isEmpty()) {
                sb.append(", ").append(comment);
            }
            sb.append(": ");

            // 输出字段名：跳过审计字段
            List<AqFieldDO> fields = fieldsByTable.get(table.getId());
            if (fields != null && !fields.isEmpty()) {
                int count = 0;
                for (AqFieldDO field : fields) {
                    if (COMPACT_SKIP_FIELDS.contains(field.getFieldName().toLowerCase())) {
                        continue;
                    }
                    if (count > 0) sb.append(", ");
                    sb.append(field.getFieldName());
                    count++;
                }
            }
            sb.append("\n");
        }

        // Foreign keys 段
        if (relations != null && !relations.isEmpty()) {
            sb.append("【Foreign keys】\n");
            for (AqTableRelationDO relation : relations) {
                sb.append(relation.getSourceTable()).append(".")
                        .append(relation.getSourceField()).append("=")
                        .append(relation.getTargetTable()).append(".")
                        .append(relation.getTargetField()).append("\n");
            }
        }

        return sb.toString();
    }

    /** 紧凑 Schema 中跳过的框架审计字段（几乎不会被业务查询用到） */
    private static final java.util.Set<String> COMPACT_SKIP_FIELDS = java.util.Set.of(
            "creator", "updater", "deleted", "tenant_id"
    );

    /**
     * 获取有效的注释（优先自定义备注）
     */
    private String getEffectiveComment(String customComment, String originalComment) {
        if (customComment != null && !customComment.isEmpty()) {
            return customComment;
        }
        return originalComment;
    }

}
