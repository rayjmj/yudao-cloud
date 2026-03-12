package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 转写回调 Request VO")
@Data
public class MeetingTranscriptionCallbackReqVO {

    @NotNull(message = "发言人ID不能为空")
    private Long speakerId;

    private String speakerName;

    private String language;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @NotBlank(message = "转写原文不能为空")
    private String textOriginal;

    private String textMainLang;

    @NotNull(message = "段索引不能为空")
    private Integer segmentIndex;

    private String extra;
}
