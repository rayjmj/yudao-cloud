package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 云盘分享 Response VO")
@Data
public class CloudShareRespVO {

    @Schema(description = "分享编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "分享类型：1-内部分享 2-外链分享", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer shareType;

    @Schema(description = "资源类型：1-文件 2-文件夹", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer resourceType;

    @Schema(description = "资源ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long resourceId;

    @Schema(description = "资源名称", example = "项目计划.xlsx")
    private String resourceName;

    @Schema(description = "分享码", example = "8a7b6c5d")
    private String shareCode;

    @Schema(description = "提取码", example = "abc123")
    private String password;

    @Schema(description = "分享链接", example = "https://xxx.com/share/8a7b6c5d")
    private String shareUrl;

    @Schema(description = "过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "查看次数", example = "50")
    private Integer viewCount;

    @Schema(description = "下载次数", example = "20")
    private Integer downloadCount;

    @Schema(description = "最大下载次数", example = "100")
    private Integer maxDownloadCount;

    @Schema(description = "状态：1-正常 2-已过期 3-已取消", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", example = "1")
    private Integer spaceType;

    @Schema(description = "创建者ID", example = "1")
    private Long creatorUserId;

    @Schema(description = "创建者名称", example = "张三")
    private String creatorUserName;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

}
