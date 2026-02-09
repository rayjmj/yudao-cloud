package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 云盘文件移动/复制 Request VO")
@Data
public class CloudFileMoveReqVO {

    @NotEmpty(message = "文件ID列表不能为空")
    @Schema(description = "文件ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1, 2, 3]")
    private List<Long> fileIds;

    @Schema(description = "文件夹ID列表", example = "[10, 20]")
    private List<Long> folderIds;

    @Schema(description = "目标文件夹ID，为空表示根目录", example = "100")
    private Long targetFolderId;

    @Schema(description = "是否复制（false为移动）", example = "false")
    private Boolean copy;

}
