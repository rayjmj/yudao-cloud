package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 云盘列表查询 Request VO")
@Data
public class CloudListReqVO {

    @Schema(description = "文件夹ID，为空表示根目录", example = "100")
    private Long folderId;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer spaceType;

    @Schema(description = "所属部门ID（部门空间时使用）", example = "10")
    private Long deptId;

    @Schema(description = "搜索关键词", example = "项目")
    private String keyword;

    @Schema(description = "文件类型筛选（MIME类型前缀）", example = "image/")
    private String fileType;

    @Schema(description = "排序字段：name, size, createTime, updateTime", example = "createTime")
    private String sortField;

    @Schema(description = "排序方向：asc, desc", example = "desc")
    private String sortOrder;

}
