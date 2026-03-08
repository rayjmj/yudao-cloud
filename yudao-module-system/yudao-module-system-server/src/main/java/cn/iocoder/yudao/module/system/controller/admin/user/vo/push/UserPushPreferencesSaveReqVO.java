package cn.iocoder.yudao.module.system.controller.admin.user.vo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Schema(description = "管理后台 - 用户推送偏好保存 Request VO")
@Data
public class UserPushPreferencesSaveReqVO {

    @Schema(description = "推送总开关（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer enabled;
    @Schema(description = "声音（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer sound;
    @Schema(description = "震动（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer vibration;
    @Schema(description = "角标（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer badge;
    @Schema(description = "IM 聊天推送（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer im;
    @Schema(description = "审批/站内信（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer approval;
    @Schema(description = "考勤打卡提醒（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer attendance;
    @Schema(description = "收到汇报（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer reportReceived;
    @Schema(description = "我的汇报被评论（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer reportCommented;
    @Schema(description = "会议开始前提醒（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer meetingRemind;
    @Schema(description = "会议提前提醒分钟数（5/10/15/30）", example = "10")
    @Min(5) @Max(30)
    private Integer meetingRemindMinutes;
    @Schema(description = "公告与新闻（0 关 1 开）", example = "1")
    @Min(0) @Max(1)
    private Integer announcementNews;
}
