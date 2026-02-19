package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - IM 草稿保存 Request VO")
@Data
public class RocketChatDraftsSaveReqVO {

    @Schema(description = "草稿 Map：key 为 roomId 或 new:userId，value 为文案")
    private Map<String, String> drafts;
}
