package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("hr_performance_score")
@KeySequence("hr_performance_score_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrPerformanceScoreDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 绩效方案ID */
    private Long schemeId;
    /** 被考核人 */
    private Long userId;
    /** 考核期间 */
    private String periodValue;
    /** 总分 */
    private BigDecimal totalScore;
    /** 等级 S/A/B/C/D */
    private String grade;
    /** 自评 */
    private String selfComment;
    /** 上级评语 */
    private String managerComment;
    /** 审批流程实例ID */
    private String processInstanceId;
    /** 0-待自评 1-待上级评 2-待HR确认 3-已完成 */
    private Integer status;

}
