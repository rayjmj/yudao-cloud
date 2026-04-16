package cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 表关系(外键) DO
 */
@TableName("aq_table_relation")
@KeySequence("aq_table_relation_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqTableRelationDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 数据源编号 */
    private Long datasourceId;
    /** 源表名 */
    private String sourceTable;
    /** 源字段名 */
    private String sourceField;
    /** 目标表名 */
    private String targetTable;
    /** 目标字段名 */
    private String targetField;

}
