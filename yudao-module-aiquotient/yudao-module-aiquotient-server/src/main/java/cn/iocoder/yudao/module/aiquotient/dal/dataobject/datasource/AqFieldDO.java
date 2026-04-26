package cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 字段 DO
 */
@TableName("aq_field")
@KeySequence("aq_field_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqFieldDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 表编号 */
    private Long tableId;
    /** 数据源编号 */
    private Long datasourceId;
    /** 字段名 */
    private String fieldName;
    /** 字段类型 */
    private String fieldType;
    /** 原始注释 */
    private String fieldComment;
    /** 自定义备注(优先使用) */
    private String customComment;
    /** 是否启用(列权限) */
    private Boolean checked;
    /** 枚举值说明（如：0=启用,1=禁用），辅助 AI 理解字段含义 */
    private String enumValues;

}
