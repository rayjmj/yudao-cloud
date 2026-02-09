package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 云盘列表项（文件/文件夹） Response VO")
@Data
public class CloudListItemRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目文档")
    private String name;

    @Schema(description = "类型：folder-文件夹 file-文件", requiredMode = Schema.RequiredMode.REQUIRED, example = "file")
    private String type;

    @Schema(description = "文件类型（MIME），仅文件有效", example = "application/pdf")
    private String mimeType;

    @Schema(description = "文件扩展名，仅文件有效", example = "pdf")
    private String extension;

    @Schema(description = "文件大小（字节），仅文件有效", example = "1024")
    private Long size;

    @Schema(description = "访问URL，仅文件有效", example = "https://xxx.com/xxx.pdf")
    private String url;

    @Schema(description = "父文件夹ID", example = "100")
    private Long parentId;

    @Schema(description = "完整路径", example = "/部门文档/技术部")
    private String path;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", example = "1")
    private Integer spaceType;

    @Schema(description = "所属部门ID", example = "10")
    private Long deptId;

    @Schema(description = "创建者/上传者ID", example = "1")
    private Long userId;

    @Schema(description = "创建者/上传者名称", example = "张三")
    private String userName;

    @Schema(description = "是否删除（回收站）", example = "false")
    private Boolean deleted;

    @Schema(description = "删除时间")
    private LocalDateTime deletedTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

    @Schema(description = "是否有子项（文件夹专用）", example = "true")
    private Boolean hasChildren;

    @Schema(description = "子项数量（文件夹专用）", example = "5")
    private Integer childCount;

}
