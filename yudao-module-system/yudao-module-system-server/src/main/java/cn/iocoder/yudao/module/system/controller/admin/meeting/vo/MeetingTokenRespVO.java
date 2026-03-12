package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 会议入会Token Response VO")
@Data
public class MeetingTokenRespVO {

    private Long meetingId;
    private String roomName;
    private String token;
    private String serverUrl;
}
