package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 云盘文件创建 Request VO")
@Data
public class CloudFileSaveReqVO {

    @Schema(description = "文件编号（修改时必填）", example = "1024")
    private Long id;

    @NotBlank(message = "文件名不能为空")
    @Schema(description = "文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目计划.xlsx")
    private String name;

    @Schema(description = "所属文件夹ID，为空表示根目录", example = "100")
    private Long folderId;

    @NotBlank(message = "文件路径不能为空")
    @Schema(description = "文件路径（存储路径）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024/01/xxx.xlsx")
    private String path;

    @NotBlank(message = "访问URL不能为空")
    @Schema(description = "访问URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://xxx.com/2024/01/xxx.xlsx")
    private String url;

    @NotNull(message = "文件大小不能为空")
    @Schema(description = "文件大小（字节）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long size;

    @Schema(description = "文件类型（MIME）", example = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    private String type;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer spaceType;

    @Schema(description = "所属部门ID（部门空间时使用）", example = "10")
    private Long deptId;

    @Schema(description = "关联的文件ID（infra_file表）", example = "1")
    private Long fileId;

}
