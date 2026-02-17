package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 群公告 Response VO")
@Data
public class RocketChatGroupAnnouncementRespVO {

    @Schema(description = "群公告内容", example = "")
    private String announcement;
}
