package cn.iocoder.yudao.module.aiquotient.controller.admin.setting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数系统设置 Response VO")
@Data
public class AqSettingRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "设置键", requiredMode = Schema.RequiredMode.REQUIRED, example = "max_query_rows")
    private String settingKey;

    @Schema(description = "设置值", requiredMode = Schema.RequiredMode.REQUIRED, example = "1000")
    private String settingValue;

    @Schema(description = "描述", example = "最大查询行数")
    private String description;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
