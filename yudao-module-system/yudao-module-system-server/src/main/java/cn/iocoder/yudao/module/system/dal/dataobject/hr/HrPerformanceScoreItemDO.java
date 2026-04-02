package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("hr_performance_score_item")
@KeySequence("hr_performance_score_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrPerformanceScoreItemDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 评分主表ID */
    private Long scoreId;
    /** 绩效指标ID */
    private Long indicatorId;
    /** 实际值 */
    private BigDecimal actualValue;
    /** 得分 */
    private BigDecimal score;
    /** 备注 */
    private String comment;

}
