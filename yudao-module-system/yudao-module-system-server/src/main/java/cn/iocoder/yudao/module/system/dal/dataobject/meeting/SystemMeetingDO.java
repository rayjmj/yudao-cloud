package cn.iocoder.yudao.module.system.dal.dataobject.meeting;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 在线会议主表 DO
 *
 * 对应表：system_meeting
 *
 * @author yudao
 */
@TableName("system_meeting")
@KeySequence("system_meeting_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemMeetingDO extends TenantBaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;

    /**
     * 组织ID（可选）
     */
    private Long orgId;

    /**
     * 会议主题
     */
    private String title;

    /**
     * 会议描述/议程
     */
    private String description;

    /**
     * 发起人用户ID
     */
    private Long organizerId;

    /**
     * 计划开始时间
     */
    private LocalDateTime startTime;

    /**
     * 计划结束时间
     */
    private LocalDateTime endTime;

    /**
     * 状态：SCHEDULED/ONGOING/ENDED/CANCELLED
     */
    private String status;

    /**
     * LiveKit 房间名
     */
    private String roomName;

    /**
     * 关联的 IM 会话ID（如 Rocket.Chat rid，数字形式）
     */
    private Long imConversationId;

    /**
     * 关联的 IM 会话 RID（Rocket.Chat 等字符串 room id）
     */
    private String imConversationRid;

    /**
     * 是否周期性会议
     */
    private Boolean isRecurring;

    /**
     * 周期规则（RRULE 或 JSON）
     */
    private String recurrenceRule;

    /**
     * 扩展字段（JSON）
     */
    private String extra;
}

