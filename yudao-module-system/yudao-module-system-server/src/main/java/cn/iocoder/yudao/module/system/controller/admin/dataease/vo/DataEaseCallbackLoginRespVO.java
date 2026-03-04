package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - DataEase OIDC 回调登录响应 VO")
@Data
public class DataEaseCallbackLoginRespVO {

    @Schema(description = "用户编号")
    private Long userId;

    @Schema(description = "租户编号")
    private Long tenantId;

    @Schema(description = "访问令牌")
    private String accessToken;

    @Schema(description = "刷新令牌")
    private String refreshToken;

    @Schema(description = "过期时间")
    private LocalDateTime expiresTime;
}
