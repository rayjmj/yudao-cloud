package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * ERP 税率模板 DO
 */
@TableName("erp_tax_template")
@KeySequence("erp_tax_template_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpTaxTemplateDO extends BaseDO {

    @TableId
    private Long id;
    /** 模板名称 */
    private String name;
    /** 税率（百分比，如 13 表示 13%） */
    private BigDecimal taxRate;
    /** 税金科目编号 */
    private Long taxAccountId;
    /** 类型：sales-销项 purchase-进项 */
    private String type;
    /** 状态：0-启用 1-停用 */
    private Integer status;
    /** 备注 */
    private String remark;

}
