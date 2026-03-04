package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 授权地址请求 VO")
@Data
public class DataEaseAuthorizeUrlReqVO {

    @Schema(description = "回调地址（可选）", example = "https://admin.example.com/dataease-callback")
    @Size(max = 512)
    private String redirectUri;

    @Schema(description = "登录成功目标地址", example = "/")
    @Size(max = 512)
    private String target;
}
