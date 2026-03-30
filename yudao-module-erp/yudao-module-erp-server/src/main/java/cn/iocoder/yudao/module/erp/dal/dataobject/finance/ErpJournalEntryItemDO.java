package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * ERP 记账凭证明细行 DO
 */
@TableName("erp_journal_entry_item")
@KeySequence("erp_journal_entry_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpJournalEntryItemDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 记账凭证编号
     */
    private Long journalEntryId;
    /**
     * 会计科目编号
     */
    private Long accountId;
    /**
     * 借方金额
     */
    private BigDecimal debitAmount;
    /**
     * 贷方金额
     */
    private BigDecimal creditAmount;
    /**
     * 成本中心编号
     */
    private Long costCenterId;
    /**
     * 摘要
     */
    private String summary;
    /**
     * 排序
     */
    private Integer sort;

}
