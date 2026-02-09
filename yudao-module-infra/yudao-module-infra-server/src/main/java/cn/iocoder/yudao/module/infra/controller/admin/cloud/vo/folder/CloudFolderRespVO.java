package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 云盘文件夹 Response VO")
@Data
public class CloudFolderRespVO {

    @Schema(description = "文件夹编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "文件夹名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目文档")
    private String name;

    @Schema(description = "父文件夹ID", example = "100")
    private Long parentId;

    @Schema(description = "完整路径", example = "/部门文档/技术部/2024")
    private String path;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer spaceType;

    @Schema(description = "所属部门ID", example = "10")
    private Long deptId;

    @Schema(description = "所有者ID", example = "1")
    private Long userId;

    @Schema(description = "创建者名称", example = "张三")
    private String userName;

    @Schema(description = "文件夹总大小（字节）", example = "1024000")
    private Long totalSize;

    @Schema(description = "默认权限级别", example = "1")
    private Integer permission;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "是否删除（回收站）", example = "false")
    private Boolean deleted;

    @Schema(description = "删除时间")
    private LocalDateTime deletedTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

    @Schema(description = "是否有子文件夹", example = "true")
    private Boolean hasChildren;

    @Schema(description = "子文件夹数量", example = "5")
    private Integer childCount;

    @Schema(description = "文件数量", example = "10")
    private Integer fileCount;

}
