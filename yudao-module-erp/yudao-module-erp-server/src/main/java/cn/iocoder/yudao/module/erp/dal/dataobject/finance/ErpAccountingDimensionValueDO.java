package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 会计维度值 DO
 */
@TableName("erp_accounting_dimension_value")
@KeySequence("erp_accounting_dimension_value_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpAccountingDimensionValueDO extends BaseDO {

    @TableId
    private Long id;
    /** 所属维度编号 */
    private Long dimensionId;
    /** 值名称 */
    private String value;
    /** 值编码 */
    private String code;
    /** 状态：0-启用 1-停用 */
    private Integer status;

}
