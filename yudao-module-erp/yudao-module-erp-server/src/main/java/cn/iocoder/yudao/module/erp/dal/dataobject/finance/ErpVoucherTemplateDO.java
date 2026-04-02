package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 凭证模板 DO
 *
 * 定义各业务类型对应的借贷科目规则，用于业务单据审核通过后自动生成记账凭证
 */
@TableName("erp_voucher_template")
@KeySequence("erp_voucher_template_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpVoucherTemplateDO extends BaseDO {

    /**
     * 模板编号
     */
    @TableId
    private Long id;
    /**
     * 业务类型：purchase_in（采购入库）、purchase_return（采购退货）、
     * sale_out（销售出库）、sale_return（销售退货）、
     * finance_receipt（收款）、finance_payment（付款）
     */
    private String bizType;
    /**
     * 模板名称
     */
    private String name;
    /**
     * 凭证类型：1-记账 2-收款 3-付款 4-转账
     */
    private Integer voucherType;
    /**
     * 借方科目编号
     */
    private Long debitAccountId;
    /**
     * 贷方科目编号
     */
    private Long creditAccountId;
    /**
     * 是否启用
     */
    private Boolean enabled;
    /**
     * 备注
     */
    private String remark;

}
