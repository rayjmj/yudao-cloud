package cn.iocoder.yudao.module.databi.controller.admin.share.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 分享链接创建/修改 Request VO")
@Data
public class ShareLinkSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "资源类型不能为空")
    private Integer resourceType;

    @Schema(description = "资源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "资源编号不能为空")
    private Long resourceId;

    @Schema(description = "密码", example = "abc123")
    private String password;

    @Schema(description = "过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

}
