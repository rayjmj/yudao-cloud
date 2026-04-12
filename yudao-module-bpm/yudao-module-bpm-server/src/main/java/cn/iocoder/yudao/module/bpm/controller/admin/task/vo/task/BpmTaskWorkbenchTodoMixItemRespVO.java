package cn.iocoder.yudao.module.bpm.controller.admin.task.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 工作台图表：待办按流程分布项")
@Data
public class BpmTaskWorkbenchTodoMixItemRespVO {

    @Schema(description = "流程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "请假申请")
    private String name;

    @Schema(description = "待办数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Long count;
}
