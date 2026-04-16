package cn.iocoder.yudao.module.aiquotient.controller.admin.setting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数系统设置新增/修改 Request VO")
@Data
public class AqSettingSaveReqVO {

    @Schema(description = "设置键", requiredMode = Schema.RequiredMode.REQUIRED, example = "max_query_rows")
    @NotEmpty(message = "设置键不能为空")
    private String key;

    @Schema(description = "设置值", requiredMode = Schema.RequiredMode.REQUIRED, example = "1000")
    @NotEmpty(message = "设置值不能为空")
    private String value;

    @Schema(description = "描述", example = "最大查询行数")
    private String description;

}
