package cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数仪表板分页 Request VO")
@Data
public class AqDashboardPageReqVO extends PageParam {

    @Schema(description = "仪表板名称", example = "销售概览")
    private String name;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
