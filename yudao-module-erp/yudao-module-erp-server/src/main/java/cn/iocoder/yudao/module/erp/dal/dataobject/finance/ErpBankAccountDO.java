package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 银行账户 DO
 *
 * 将结算账户（erp_account）与银行渠道关联，扩展银行账号信息
 */
@TableName("erp_bank_account")
@KeySequence("erp_bank_account_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpBankAccountDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 关联结算账户编号
     *
     * 关联 {@link ErpAccountDO#getId()}
     */
    private Long accountId;
    /**
     * 关联银行渠道编号
     *
     * 关联 {@link ErpBankChannelDO#getId()}
     */
    private Long channelId;
    /**
     * 银行账号
     */
    private String bankAccountNo;
    /**
     * 银行户名
     */
    private String bankAccountName;
    /**
     * 开户行名称
     */
    private String bankName;
    /**
     * 联行号/支行编码
     */
    private String bankBranchCode;
    /**
     * 币种，默认 CNY
     */
    private String currency;
    /**
     * 关联会计科目编号
     *
     * 关联 {@link ErpChartOfAccountDO#getId()}
     */
    private Long chartAccountId;
    /**
     * 状态：0-启用 1-停用
     */
    private Integer status;

}
