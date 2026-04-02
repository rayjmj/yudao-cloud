package cn.iocoder.yudao.module.crm.dal.dataobject.incentive;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 销售目标 DO
 */
@TableName(value = "incentive_sales_target")
@KeySequence("incentive_sales_target_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncentiveSalesTargetDO extends BaseDO {

    @TableId
    private Long id;
    /** 维度：1-公司 2-大区 3-个人 4-经销商 */
    private Integer dimensionType;
    /** 维度ID（部门ID/用户ID/经销商ID） */
    private Long dimensionId;
    /** 产品线：0-全部 1-OK镜 2-RGP 3-护理液 */
    private Integer productLine;
    /** 期间类型：1-年度 2-季度 3-月度 */
    private Integer periodType;
    /** 期间值（如 "2026-Q1", "2026-03"） */
    private String periodValue;
    /** 目标金额 */
    private BigDecimal targetAmount;
    /** 实际完成金额 */
    private BigDecimal actualAmount;
    /** 完成率 */
    private BigDecimal completionRate;
    /** 备注 */
    private String remark;

}
