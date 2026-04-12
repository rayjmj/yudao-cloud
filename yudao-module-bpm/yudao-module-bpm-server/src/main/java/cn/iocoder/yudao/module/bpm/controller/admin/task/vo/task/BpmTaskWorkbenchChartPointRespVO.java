package cn.iocoder.yudao.module.bpm.controller.admin.task.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - 工作台图表：按日统计点")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BpmTaskWorkbenchChartPointRespVO {

    @Schema(description = "日期 yyyy-MM-dd", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-04-12")
    private String date;

    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Long count;
}
