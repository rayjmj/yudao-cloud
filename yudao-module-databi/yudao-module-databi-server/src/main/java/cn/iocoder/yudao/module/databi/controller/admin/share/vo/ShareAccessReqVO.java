package cn.iocoder.yudao.module.databi.controller.admin.share.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Schema(description = "管理后台 - 公开访问分享 Request VO")
@Data
public class ShareAccessReqVO {

    @Schema(description = "分享令牌", requiredMode = Schema.RequiredMode.REQUIRED, example = "abc123def456")
    @NotBlank(message = "分享令牌不能为空")
    private String token;

    @Schema(description = "密码", example = "abc123")
    private String password;

}
