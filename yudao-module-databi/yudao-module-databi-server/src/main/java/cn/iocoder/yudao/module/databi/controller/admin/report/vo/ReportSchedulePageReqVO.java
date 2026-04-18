package cn.iocoder.yudao.module.databi.controller.admin.report.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 报表调度分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ReportSchedulePageReqVO extends PageParam {

    @Schema(description = "报表名称，模糊匹配", example = "日报")
    private String name;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

}
