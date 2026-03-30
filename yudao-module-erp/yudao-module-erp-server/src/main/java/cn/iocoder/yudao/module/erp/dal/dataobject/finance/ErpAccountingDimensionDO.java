package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 会计维度 DO
 */
@TableName("erp_accounting_dimension")
@KeySequence("erp_accounting_dimension_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpAccountingDimensionDO extends BaseDO {

    @TableId
    private Long id;
    /** 维度名称，如：项目、部门、产品线 */
    private String name;
    /** 维度编码 */
    private String code;
    /** 状态：0-启用 1-停用 */
    private Integer status;

}
