package cn.iocoder.yudao.module.databi.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * DataBI 表元数据 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_table_meta", autoResultMap = true)
@KeySequence("databi_table_meta_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableMetaDO extends TenantBaseDO {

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
     * 表名
     */
    private String tableName;
    /**
     * 表注释
     */
    private String tableComment;

}
