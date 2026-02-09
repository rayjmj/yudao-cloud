package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 云盘分享更新 Request VO")
@Data
public class CloudShareUpdateReqVO {

    @NotNull(message = "分享编号不能为空")
    @Schema(description = "分享编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "提取码（外链分享时使用）", example = "abc123")
    private String password;

    @Schema(description = "过期时间，为空表示永不过期")
    private LocalDateTime expireTime;

    @Schema(description = "最大下载次数，为空表示不限制", example = "100")
    private Integer maxDownloadCount;

}
