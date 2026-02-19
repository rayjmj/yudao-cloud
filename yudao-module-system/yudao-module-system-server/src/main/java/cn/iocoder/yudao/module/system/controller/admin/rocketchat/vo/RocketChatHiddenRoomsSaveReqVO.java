package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 不显示的会话列表保存 Request VO")
@Data
public class RocketChatHiddenRoomsSaveReqVO {

    @Schema(description = "不显示的 RC 房间 ID 列表", example = "[\"rid1\",\"rid2\"]")
    private List<String> rids;
}
