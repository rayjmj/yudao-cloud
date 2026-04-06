package cn.iocoder.yudao.module.crm.dal.dataobject.marketing;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 学术会议/活动 DO
 *
 * @author yudao
 */
@TableName(value = "marketing_academic_event")
@KeySequence("marketing_academic_event_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingAcademicEventDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 活动名称
     */
    private String name;
    /**
     * 类型：1-全国年会 2-区域沙龙 3-科室会 4-手术演示
     */
    private Integer eventType;
    /**
     * 状态：0-筹备中 1-进行中 2-已结束 3-已取消
     */
    private Integer status;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 地点
     */
    private String location;
    /**
     * 预算金额
     */
    private BigDecimal budgetAmount;
    /**
     * 关联ERP预算
     */
    private Long budgetId;
    /**
     * 实际费用
     */
    private BigDecimal actualCost;
    /**
     * 负责人 → AdminUser
     */
    private Long ownerUserId;
    /**
     * 费用审批 → BPM
     */
    private String processInstanceId;
    /**
     * 备注
     */
    private String remark;
    /**
     * 费用科目（ERP 科目编号）
     */
    private Long accountId;
    /**
     * ERP 记账凭证编号（活动结算入账）
     */
    private Long journalEntryId;

}
