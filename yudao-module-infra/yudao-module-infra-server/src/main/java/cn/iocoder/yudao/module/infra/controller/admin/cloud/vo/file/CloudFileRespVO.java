package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 云盘文件 Response VO")
@Data
public class CloudFileRespVO {

    @Schema(description = "文件编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目计划.xlsx")
    private String name;

    @Schema(description = "原始文件名", example = "项目计划_v1.xlsx")
    private String originalName;

    @Schema(description = "所属文件夹ID", example = "100")
    private Long folderId;

    @Schema(description = "文件路径", example = "2024/01/xxx.xlsx")
    private String path;

    @Schema(description = "访问URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://xxx.com/2024/01/xxx.xlsx")
    private String url;

    @Schema(description = "文件大小（字节）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long size;

    @Schema(description = "文件类型（MIME）", example = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    private String type;

    @Schema(description = "文件扩展名", example = "xlsx")
    private String extension;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer spaceType;

    @Schema(description = "所属部门ID", example = "10")
    private Long deptId;

    @Schema(description = "上传者ID", example = "1")
    private Long userId;

    @Schema(description = "上传者名称", example = "张三")
    private String userName;

    @Schema(description = "关联的文件ID（infra_file表）", example = "1")
    private Long fileId;

    @Schema(description = "是否删除（回收站）", example = "false")
    private Boolean deleted;

    @Schema(description = "删除时间")
    private LocalDateTime deletedTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

}
