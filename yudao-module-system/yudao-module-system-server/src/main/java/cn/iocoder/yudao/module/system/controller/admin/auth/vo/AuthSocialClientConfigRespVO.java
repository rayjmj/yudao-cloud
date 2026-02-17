package cn.iocoder.yudao.module.system.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - 社交客户端配置 Response VO（仅返回 clientId/appId，供 App 端初始化 SDK）")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthSocialClientConfigRespVO {

    @Schema(description = "客户端编号（对应各平台的 appKey/appId，仅用于 App 端初始化 SDK，不包含 clientSecret）", example = "wx1234567890")
    private String clientId;

    @Schema(description = "是否已配置且启用", example = "true")
    private Boolean enabled;
}
