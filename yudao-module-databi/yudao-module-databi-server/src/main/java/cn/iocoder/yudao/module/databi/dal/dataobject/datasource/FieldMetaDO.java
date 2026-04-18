package cn.iocoder.yudao.module.databi.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * DataBI 字段元数据 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_field_meta", autoResultMap = true)
@KeySequence("databi_field_meta_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldMetaDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 数据源编号
     *
     * 关联 {@link DatasourceDO#getId()}
     */
    private Long datasourceId;
    /**
     * 表元数据编号
     *
     * 关联 {@link TableMetaDO#getId()}
     */
    private Long tableMetaId;
    /**
     * 字段名
     */
    private String fieldName;
    /**
     * 字段类型
     */
    private String fieldType;
    /**
     * 字段注释
     */
    private String fieldComment;
    /**
     * 是否主键
     */
    private Boolean isPrimaryKey;
    /**
     * 是否可为空
     */
    private Boolean nullable;
    /**
     * 字段顺序
     */
    private Integer ordinalPosition;

}
