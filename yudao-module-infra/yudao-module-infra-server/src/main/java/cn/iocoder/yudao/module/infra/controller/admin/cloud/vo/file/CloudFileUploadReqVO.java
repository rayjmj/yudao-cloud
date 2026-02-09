package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Schema(description = "管理后台 - 云盘文件上传 Request VO")
@Data
public class CloudFileUploadReqVO {

    @NotNull(message = "文件不能为空")
    @Schema(description = "文件", requiredMode = Schema.RequiredMode.REQUIRED)
    private MultipartFile file;

    @Schema(description = "所属文件夹ID，为空表示根目录", example = "100")
    private Long folderId;

    @NotNull(message = "空间类型不能为空")
    @Schema(description = "空间类型：1-个人 2-部门 3-企业", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer spaceType;

    @Schema(description = "所属部门ID（部门空间时使用）", example = "10")
    private Long deptId;

}
