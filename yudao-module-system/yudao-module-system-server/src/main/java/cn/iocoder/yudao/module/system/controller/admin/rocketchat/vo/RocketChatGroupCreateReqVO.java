package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 发起群聊请求")
@Data
public class RocketChatGroupCreateReqVO {

    @Schema(description = "群名称，选填，默认「群聊」", example = "项目组")
    private String name;

    @Schema(description = "成员用户 ID 列表（芋道用户 ID）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[2, 3, 5]")
    @NotEmpty(message = "成员列表不能为空")
    private List<Long> memberUserIds;
}
