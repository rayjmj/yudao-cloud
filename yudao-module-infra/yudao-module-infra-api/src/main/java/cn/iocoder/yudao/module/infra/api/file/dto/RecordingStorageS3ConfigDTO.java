package cn.iocoder.yudao.module.infra.api.file.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 会议录制存储 S3 配置 DTO
 * <p>
 * 用于 LiveKit Egress 等需要 S3 凭证的场景，与 Web 端「文件配置」主配置（S3 类型）一致。
 * </p>
 *
 * @author yudao
 */
@Schema(description = "RPC 服务 - 会议录制 S3 存储配置 DTO")
@Data
public class RecordingStorageS3ConfigDTO {

    @Schema(description = "访问 Key", requiredMode = Schema.RequiredMode.REQUIRED)
    private String accessKey;

    @Schema(description = "访问 Secret", requiredMode = Schema.RequiredMode.REQUIRED)
    private String accessSecret;

    @Schema(description = "Bucket", requiredMode = Schema.RequiredMode.REQUIRED)
    private String bucket;

    @Schema(description = "Endpoint，如 https://oss-cn-hangzhou.aliyuncs.com")
    private String endpoint;

    @Schema(description = "Region，可选")
    private String region;

}
