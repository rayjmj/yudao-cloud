package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 云盘外链访问 Request VO")
@Data
public class CloudShareAccessReqVO {

    @NotBlank(message = "分享码不能为空")
    @Schema(description = "分享码", requiredMode = Schema.RequiredMode.REQUIRED, example = "8a7b6c5d")
    private String shareCode;

    @Schema(description = "提取码", example = "abc123")
    private String password;

}
