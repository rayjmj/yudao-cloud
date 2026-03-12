package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 获取会议入会Token Request VO")
@Data
public class MeetingTokenReqVO {

    @Schema(description = "目标角色", example = "ATTENDEE")
    private String targetRole;

    @Schema(description = "设备类型", example = "web")
    private String deviceType;

    @Schema(description = "语言偏好", example = "zh-CN")
    private String languagePref;
}
