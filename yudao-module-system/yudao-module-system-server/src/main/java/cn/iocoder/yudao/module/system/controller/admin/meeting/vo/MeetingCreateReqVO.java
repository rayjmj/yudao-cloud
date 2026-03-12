package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 创建在线会议 Request VO")
@Data
public class MeetingCreateReqVO {

    @Schema(description = "会议标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目周会")
    @NotBlank(message = "会议标题不能为空")
    @Size(max = 255, message = "会议标题不能超过255字")
    private String title;

    @Schema(description = "会议描述")
    private String description;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @Schema(description = "参与人列表")
    @Valid
    private List<ParticipantVO> participants;

    @Schema(description = "IM 会话ID（数字）")
    private Long imConversationId;

    @Schema(description = "IM 会话 RID（Rocket.Chat 等字符串 room id）")
    private String imConversationRid;

    @Schema(description = "是否周期性会议")
    private Boolean isRecurring;

    @Schema(description = "周期规则")
    private String recurrenceRule;

    @Schema(description = "扩展信息JSON")
    private String extra;

    @Data
    public static class ParticipantVO {
        @Schema(description = "用户ID")
        @NotNull(message = "参与人userId不能为空")
        private Long userId;

        @Schema(description = "角色: HOST/CO_HOST/ATTENDEE/VIEWER", example = "ATTENDEE")
        private String role;

        @Schema(description = "语言偏好", example = "zh-CN")
        private String languagePref;
    }
}
