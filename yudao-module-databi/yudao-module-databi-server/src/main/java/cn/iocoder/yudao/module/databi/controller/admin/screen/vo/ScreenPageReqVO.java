package cn.iocoder.yudao.module.databi.controller.admin.screen.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 大屏分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ScreenPageReqVO extends PageParam {

    @Schema(description = "大屏名称，模糊匹配", example = "数据大屏")
    private String name;

    @Schema(description = "发布状态", example = "published")
    private String status;

}
