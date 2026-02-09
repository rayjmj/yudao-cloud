package cn.iocoder.yudao.module.infra.controller.admin.job.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 定时任务分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class JobPageReqVO extends PageParam {

    @Schema(description = "任务名称（模糊匹配）", example = "考勤日汇总")
    private String name;

    @Schema(description = "任务状态", example = "1")
    private Integer status;

    @Schema(description = "处理器的名字（模糊匹配）", example = "attendance")
    private String handlerName;

}
