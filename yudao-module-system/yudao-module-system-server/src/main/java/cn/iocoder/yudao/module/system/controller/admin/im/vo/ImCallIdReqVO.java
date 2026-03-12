package cn.iocoder.yudao.module.system.controller.admin.im.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 通话ID 请求 VO（用于 reject/end 等简单操作）
 *
 * @author yudao
 */
@Schema(description = "管理后台 - IM 通话ID Request VO")
@Data
public class ImCallIdReqVO {

    @Schema(description = "通话ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "callId 不能为空")
    private Long callId;
}

