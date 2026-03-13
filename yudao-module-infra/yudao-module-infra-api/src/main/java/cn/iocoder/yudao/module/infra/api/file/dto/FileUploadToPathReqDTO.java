package cn.iocoder.yudao.module.infra.api.file.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "RPC 服务 - 上传到指定路径 Request DTO")
@Data
public class FileUploadToPathReqDTO {

    @Schema(description = "存储路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "meeting-transcriptions/1/123/content.json")
    @NotEmpty(message = "路径不能为空")
    private String path;

    @Schema(description = "文件内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "文件内容不能为空")
    private byte[] content;

    @Schema(description = "MIME 类型", example = "application/json")
    private String type;

}
