package cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 表 DO
 */
@TableName("aq_table")
@KeySequence("aq_table_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqTableDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 数据源编号 */
    private Long datasourceId;
    /** 表名 */
    private String tableName;
    /** 原始注释 */
    private String tableComment;
    /** 自定义备注(优先使用) */
    private String customComment;
    /** 是否启用 */
    private Boolean checked;

}
