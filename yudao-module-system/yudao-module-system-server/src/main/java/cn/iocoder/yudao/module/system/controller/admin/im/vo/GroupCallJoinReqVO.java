package cn.iocoder.yudao.module.system.controller.admin.im.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 加入群通话 Request VO")
@Data
public class GroupCallJoinReqVO {

    @Schema(description = "群通话ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "callId 不能为空")
    private Long callId;
}
