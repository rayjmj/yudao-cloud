package cn.iocoder.yudao.module.databi.controller.admin.template.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Schema(description = "管理后台 - 应用模板 Request VO")
@Data
public class TemplateApplyReqVO {

    @Schema(description = "模板编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "模板编号不能为空")
    private Long templateId;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "字段映射")
    private Map<String, String> fieldMapping;

}
