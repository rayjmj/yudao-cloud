package cn.iocoder.yudao.module.system.controller.admin.im.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 请求：接听 IM 通话
 *
 * @author yudao
 */
@Schema(description = "管理后台 - 接听 IM 通话 Request VO")
@Data
public class ImCallAcceptReqVO {

    @Schema(description = "通话ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "callId 不能为空")
    private Long callId;
}

