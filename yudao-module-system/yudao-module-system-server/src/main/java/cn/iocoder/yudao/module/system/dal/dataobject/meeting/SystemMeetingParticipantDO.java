package cn.iocoder.yudao.module.system.dal.dataobject.meeting;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 在线会议参与人 DO
 *
 * 对应表：system_meeting_participant
 *
 * @author yudao
 */
@TableName("system_meeting_participant")
@KeySequence("system_meeting_participant_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemMeetingParticipantDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 会议ID
     */
    private Long meetingId;

    /**
     * 内部用户ID
     */
    private Long userId;

    /**
     * 外部参会人邮箱
     */
    private String externalEmail;

    /**
     * 外部参会人显示名
     */
    private String externalName;

    /**
     * 角色：HOST/CO_HOST/ATTENDEE/VIEWER
     */
    private String role;

    /**
     * 邀请状态：INVITED/ACCEPTED/DECLINED/TENTATIVE
     */
    private String inviteStatus;

    /**
     * 参会状态：NOT_JOINED/JOINED/LEFT
     */
    private String joinStatus;

    /**
     * 偏好语言（zh-CN/en-US/ja-JP 等）
     */
    private String languagePref;

    /**
     * 扩展字段（JSON）
     */
    private String extra;
}

