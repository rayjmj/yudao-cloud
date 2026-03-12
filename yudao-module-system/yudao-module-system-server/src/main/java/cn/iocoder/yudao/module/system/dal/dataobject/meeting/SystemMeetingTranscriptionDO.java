package cn.iocoder.yudao.module.system.dal.dataobject.meeting;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 在线会议转写记录 DO
 *
 * 对应表：system_meeting_transcription
 *
 * @author yudao
 */
@TableName("system_meeting_transcription")
@KeySequence("system_meeting_transcription_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemMeetingTranscriptionDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 会议ID，关联 system_meeting.id */
    private Long meetingId;

    /** LiveKit 房间名（冗余） */
    private String roomName;

    /** 说话人用户ID（内部用户时填） */
    private Long speakerId;

    /** 说话人名称（外部/展示用） */
    private String speakerName;

    /** 原文语言（zh/en/ja 等） */
    private String language;

    /** 本段开始时间 */
    private LocalDateTime startTime;

    /** 本段结束时间 */
    private LocalDateTime endTime;

    /** 原文转写文本 */
    private String textOriginal;

    /** 翻译成会议主语言后的文本 */
    private String textMainLang;

    /** 段落顺序号 */
    private Integer segmentIndex;

    /** 扩展字段（置信度、词级时间戳等） */
    private String extra;
}

