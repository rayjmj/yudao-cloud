package cn.iocoder.yudao.module.system.dal.dataobject.meeting;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 在线会议纪要 DO
 *
 * 对应表：system_meeting_summary
 *
 * @author yudao
 */
@TableName("system_meeting_summary")
@KeySequence("system_meeting_summary_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemMeetingSummaryDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 会议ID，关联 system_meeting.id */
    private Long meetingId;

    /** 纪要语言（与会议主语言或用户偏好一致） */
    private String language;

    /** 会议纪要正文 */
    private String summary;

    /** 决议/结论（JSON 或纯文本） */
    private String decisions;

    /** 待办事项（JSON 或纯文本） */
    private String actionItems;

    /** 生成方式（如 livekit-inference / openai） */
    private String generatedBy;

    /** 生成时间 */
    private LocalDateTime generatedAt;

    /** 扩展字段 */
    private String extra;
}

