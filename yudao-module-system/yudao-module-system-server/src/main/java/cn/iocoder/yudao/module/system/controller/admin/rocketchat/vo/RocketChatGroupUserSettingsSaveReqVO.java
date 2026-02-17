package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 群组用户设置保存 Request VO")
@Data
public class RocketChatGroupUserSettingsSaveReqVO {

    @Schema(description = "消息免打扰", example = "false")
    private Boolean mute;
    @Schema(description = "置顶聊天", example = "false")
    private Boolean pin;
    @Schema(description = "保存到通讯录", example = "true")
    private Boolean saveToContacts;
    @Schema(description = "提醒", example = "false")
    private Boolean remind;
    @Schema(description = "备注", example = "")
    private String remark;
    @Schema(description = "我在本群的昵称", example = "")
    private String myNickname;
}
