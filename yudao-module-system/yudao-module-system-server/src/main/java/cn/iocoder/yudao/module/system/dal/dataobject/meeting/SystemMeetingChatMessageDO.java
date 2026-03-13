package cn.iocoder.yudao.module.system.dal.dataobject.meeting;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 在线会议会中聊天消息 DO
 *
 * @author yudao
 */
@TableName("system_meeting_chat_message")
@KeySequence("system_meeting_chat_message_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemMeetingChatMessageDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 会议ID */
    private Long meetingId;

    /** 发送者用户ID */
    private Long senderId;

    /** 发送者显示名（冗余） */
    private String senderName;

    /** 私聊目标用户ID，null 表示群发所有人 */
    private Long targetUserId;

    /** 消息内容 */
    private String content;

    /** 消息类型：TEXT/EMOJI/IMAGE/FILE */
    private String msgType;

    /** 附件访问 URL */
    private String attachmentUrl;

    /** 附件原名 */
    private String attachmentName;

    /** 附件大小 bytes */
    private Long attachmentSize;

    /** MIME 类型 */
    private String attachmentMime;
}
