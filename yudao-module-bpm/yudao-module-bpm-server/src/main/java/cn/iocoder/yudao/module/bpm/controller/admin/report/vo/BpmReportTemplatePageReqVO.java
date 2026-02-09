package cn.iocoder.yudao.module.bpm.controller.admin.report.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 汇报模板分页 Request VO")
@Data
public class BpmReportTemplatePageReqVO extends PageParam {

    @Schema(description = "模板名称", example = "日报")
    private String name;

    @Schema(description = "类型：1=日报 2=周报 3=月报 4=自主汇报 5=营业报告 6=销售业绩", example = "1")
    private Integer type;

    @Schema(description = "状态：0=启用 1=禁用", example = "0")
    private Integer status;

}
