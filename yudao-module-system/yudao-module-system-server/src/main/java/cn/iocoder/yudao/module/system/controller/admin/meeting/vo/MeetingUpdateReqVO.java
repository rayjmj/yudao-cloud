package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 更新在线会议 Request VO")
@Data
public class MeetingUpdateReqVO {

    @Schema(description = "会议ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会议ID不能为空")
    private Long id;

    @Schema(description = "会议标题")
    @Size(max = 255, message = "会议标题不能超过255字")
    private String title;

    @Schema(description = "会议描述")
    private String description;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "扩展信息JSON")
    private String extra;
}
