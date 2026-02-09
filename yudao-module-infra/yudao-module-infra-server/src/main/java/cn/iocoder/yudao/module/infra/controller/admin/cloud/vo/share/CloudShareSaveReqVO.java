package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 云盘分享创建 Request VO")
@Data
public class CloudShareSaveReqVO {

    @Schema(description = "分享编号（修改时必填）", example = "1024")
    private Long id;

    @NotNull(message = "分享类型不能为空")
    @Schema(description = "分享类型：1-内部分享 2-外链分享", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer shareType;

    @NotNull(message = "资源类型不能为空")
    @Schema(description = "资源类型：1-文件 2-文件夹", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer resourceType;

    @NotNull(message = "资源ID不能为空")
    @Schema(description = "资源ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long resourceId;

    @Schema(description = "提取码（外链分享时使用）", example = "abc123")
    private String password;

    @Schema(description = "过期时间，为空表示永不过期（前端发送时间戳毫秒）")
    private LocalDateTime expireTime;

    @Schema(description = "最大下载次数，为空表示不限制", example = "100")
    private Integer maxDownloadCount;

}
