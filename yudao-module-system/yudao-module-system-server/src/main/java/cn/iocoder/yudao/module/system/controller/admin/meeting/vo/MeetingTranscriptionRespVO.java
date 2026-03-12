package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 会议转写记录 Response VO")
@Data
public class MeetingTranscriptionRespVO {

    private Long id;
    private Long meetingId;
    private Long speakerId;
    private String speakerName;
    private String language;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String textOriginal;
    private String textMainLang;
    private Integer segmentIndex;
}
