package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.erp.enums.finance.ErpBalanceDirectionEnum;
import cn.iocoder.yudao.module.erp.enums.finance.ErpRootTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 会计科目 DO
 *
 * 科目编码遵循中国《企业会计准则》4 位编码规范（公共知识）
 */
@TableName("erp_chart_of_account")
@KeySequence("erp_chart_of_account_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpChartOfAccountDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 科目编码
     */
    private String accountCode;
    /**
     * 科目名称
     */
    private String accountName;
    /**
     * 父级科目 ID（树形结构，0 表示顶级）
     */
    private Long parentId;
    /**
     * 根类型
     *
     * 枚举 {@link ErpRootTypeEnum}
     */
    private Integer rootType;
    /**
     * 科目类型细分（如 bank、cash、receivable、payable、expense、income 等）
     */
    private String accountType;
    /**
     * 是否为科目组（父节点，不可直接过账）
     */
    private Boolean isGroup;
    /**
     * 余额方向
     *
     * 枚举 {@link ErpBalanceDirectionEnum}
     */
    private Integer balanceDirection;
    /**
     * 状态：0-启用 1-停用
     */
    private Integer status;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 备注
     */
    private String remark;

}
