package cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数仪表板 Response VO")
@Data
public class AqDashboardRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "仪表板名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售概览")
    private String name;

    @Schema(description = "描述", example = "销售数据概览仪表板")
    private String description;

    @Schema(description = "布局配置(JSON)")
    private String layoutConfig;

    @Schema(description = "状态: 0=草稿 1=已发布", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
