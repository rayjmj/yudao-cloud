package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 云盘文件夹树 Response VO")
@Data
public class CloudFolderTreeRespVO {

    @Schema(description = "文件夹编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "文件夹名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目文档")
    private String name;

    @Schema(description = "父文件夹ID", example = "100")
    private Long parentId;

    @Schema(description = "完整路径", example = "/部门文档/技术部/2024")
    private String path;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", example = "1")
    private Integer spaceType;

    @Schema(description = "是否有子文件夹", example = "true")
    private Boolean hasChildren;

    @Schema(description = "子文件夹列表")
    private List<CloudFolderTreeRespVO> children;

}
