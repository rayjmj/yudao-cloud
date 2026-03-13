package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 会议聊天附件上传 Response VO")
@Data
public class MeetingChatUploadRespVO {

    @Schema(description = "附件访问 URL", requiredMode = Schema.RequiredMode.REQUIRED)
    private String url;

    @Schema(description = "附件原名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "附件大小 bytes")
    private Long size;

    @Schema(description = "MIME 类型")
    private String mimeType;
}
