package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 云盘分享分页 Request VO")
@Data
public class CloudSharePageReqVO extends PageParam {

    @Schema(description = "分享类型：1-内部分享 2-外链分享", example = "2")
    private Integer shareType;

    @Schema(description = "资源类型：1-文件 2-文件夹", example = "1")
    private Integer resourceType;

    @Schema(description = "状态：1-正常 2-已过期 3-已取消", example = "1")
    private Integer status;

    @Schema(description = "资源名称，模糊匹配", example = "项目")
    private String resourceName;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", example = "1")
    private Integer spaceType;

}
