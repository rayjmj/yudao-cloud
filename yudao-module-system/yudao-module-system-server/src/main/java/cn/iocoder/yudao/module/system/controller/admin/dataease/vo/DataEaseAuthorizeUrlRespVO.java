package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 授权地址响应 VO")
@Data
public class DataEaseAuthorizeUrlRespVO {

    @Schema(description = "可直接跳转的授权地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String authorizeUrl;

    @Schema(description = "state（前端可用于调试）")
    private String state;

    @Schema(description = "nonce（前端可用于调试）")
    private String nonce;
}
