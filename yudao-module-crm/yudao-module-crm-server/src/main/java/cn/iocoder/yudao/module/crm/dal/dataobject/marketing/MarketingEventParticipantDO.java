package cn.iocoder.yudao.module.crm.dal.dataobject.marketing;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * CRM 参会人员 DO
 *
 * @author yudao
 */
@TableName(value = "marketing_event_participant")
@KeySequence("marketing_event_participant_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingEventParticipantDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 活动编号
     */
    private Long eventId;
    /**
     * 医师编号 → crm_doctor.id
     */
    private Long doctorId;
    /**
     * 邀请状态：0-已邀请 1-已确认 2-已拒绝
     */
    private Integer inviteStatus;
    /**
     * 签到状态：0-未签到 1-已签到
     */
    private Integer checkInStatus;
    /**
     * 签到时间
     */
    private LocalDateTime checkInTime;
    /**
     * 会后跟进任务是否已生成
     */
    private Boolean followUpCreated;
    /**
     * 备注
     */
    private String remark;

}
