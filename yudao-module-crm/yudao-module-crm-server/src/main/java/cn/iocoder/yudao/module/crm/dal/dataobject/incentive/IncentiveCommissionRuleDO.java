package cn.iocoder.yudao.module.crm.dal.dataobject.incentive;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 提成规则 DO
 */
@TableName(value = "incentive_commission_rule")
@KeySequence("incentive_commission_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncentiveCommissionRuleDO extends BaseDO {

    @TableId
    private Long id;
    /** 规则名称 */
    private String name;
    /** 适用岗位（JSON数组） */
    private String applyPostIds;
    /** 阶梯规则（JSON） */
    private String ladderRules;
    /** 计提基准：1-按回款 2-按出货 */
    private Integer baseType;
    /** 生效日期 */
    private LocalDate effectiveDate;
    /** 失效日期 */
    private LocalDate expiryDate;
    /** 状态：0-启用 1-停用 */
    private Integer status;

}
