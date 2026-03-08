package cn.iocoder.yudao.module.system.controller.admin.user.vo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 用户推送偏好 Response VO")
@Data
public class UserPushPreferencesRespVO {

    @Schema(description = "推送总开关", example = "1")
    private Integer enabled;
    @Schema(description = "声音", example = "1")
    private Integer sound;
    @Schema(description = "震动", example = "1")
    private Integer vibration;
    @Schema(description = "角标", example = "1")
    private Integer badge;
    @Schema(description = "IM 聊天推送", example = "1")
    private Integer im;
    @Schema(description = "审批/站内信", example = "1")
    private Integer approval;
    @Schema(description = "考勤打卡提醒", example = "1")
    private Integer attendance;
    @Schema(description = "收到汇报", example = "1")
    private Integer reportReceived;
    @Schema(description = "我的汇报被评论", example = "1")
    private Integer reportCommented;
    @Schema(description = "会议开始前提醒", example = "1")
    private Integer meetingRemind;
    @Schema(description = "会议提前提醒分钟数", example = "10")
    private Integer meetingRemindMinutes;
    @Schema(description = "公告与新闻", example = "1")
    private Integer announcementNews;
}
