package cn.iocoder.yudao.module.crm.dal.dataobject.incentive;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 经销商返利政策 DO
 */
@TableName(value = "incentive_dealer_rebate_policy")
@KeySequence("incentive_dealer_rebate_policy_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncentiveDealerRebatePolicyDO extends BaseDO {

    @TableId
    private Long id;
    /** 政策名称 */
    private String name;
    /** 经销商ID（空=适用所有同级别经销商） */
    private Long dealerId;
    /** 适用经销商级别 */
    private Integer dealerLevel;
    /** 返利类型：1-年返 2-季返 3-达量奖 */
    private Integer rebateType;
    /** 阶梯规则（JSON） */
    private String ladderRules;
    /** 生效日期 */
    private LocalDate effectiveDate;
    /** 失效日期 */
    private LocalDate expiryDate;
    /** 状态：0-启用 1-停用 */
    private Integer status;

}
