package cn.iocoder.yudao.module.databi.controller.admin.dashboard.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 仪表盘分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DashboardPageReqVO extends PageParam {

    @Schema(description = "仪表盘名称，模糊匹配", example = "销售概览")
    private String name;

    @Schema(description = "发布状态", example = "published")
    private String status;

}
