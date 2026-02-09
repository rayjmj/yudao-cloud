package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 云盘回收站项目 Response VO")
@Data
public class CloudRecycleItemRespVO {

    @Schema(description = "记录ID", example = "1")
    private Long id;

    @Schema(description = "资源类型：1-文件 2-文件夹", example = "1")
    private Integer resourceType;

    @Schema(description = "资源ID", example = "100")
    private Long resourceId;

    @Schema(description = "资源名称", example = "文档.docx")
    private String resourceName;

    @Schema(description = "原位置路径", example = "/工作文档/项目")
    private String originalPath;

    @Schema(description = "文件大小（字节）", example = "1024000")
    private Long size;

    @Schema(description = "删除时间")
    private LocalDateTime deletedTime;

    @Schema(description = "删除者ID", example = "1")
    private Long deletedBy;

    @Schema(description = "删除者名称", example = "管理员")
    private String deletedByName;

    @Schema(description = "空间类型", example = "1")
    private Integer spaceType;

    @Schema(description = "部门ID", example = "10")
    private Long deptId;

}
