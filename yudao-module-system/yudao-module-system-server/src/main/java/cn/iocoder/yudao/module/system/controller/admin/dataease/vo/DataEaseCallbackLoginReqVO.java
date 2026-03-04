package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - DataEase OIDC 回调登录请求 VO")
@Data
public class DataEaseCallbackLoginReqVO {

    @Schema(description = "OIDC code", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "code 不能为空")
    private String code;

    @Schema(description = "state", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "state 不能为空")
    private String state;

    @Schema(description = "nonce", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "nonce 不能为空")
    private String nonce;

    @Schema(description = "回调地址", example = "https://admin.example.com/dataease-callback")
    @Size(max = 512)
    private String redirectUri;
}
