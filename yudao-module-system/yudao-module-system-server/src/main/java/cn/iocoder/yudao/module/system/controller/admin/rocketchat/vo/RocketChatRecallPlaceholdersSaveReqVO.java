package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - IM 撤回占位保存 Request VO（placeholders 为 JSON 字符串）")
@Data
public class RocketChatRecallPlaceholdersSaveReqVO {

    @Schema(description = "撤回占位 JSON 字符串：key 为 roomId，value 为 RecallPlaceholder[]")
    private String placeholders;
}
