package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("hr_performance_indicator")
@KeySequence("hr_performance_indicator_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrPerformanceIndicatorDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 绩效方案ID */
    private Long schemeId;
    /** 指标名称 */
    private String name;
    /** 类型：1-定量 2-定性 */
    private Integer indicatorType;
    /** 数据来源 */
    private String dataSource;
    /** 权重（百分比） */
    private BigDecimal weight;
    /** 目标值 */
    private BigDecimal targetValue;
    /** 评分规则（JSON） */
    private String scoringRule;
    /** 排序 */
    private Integer sort;

}
