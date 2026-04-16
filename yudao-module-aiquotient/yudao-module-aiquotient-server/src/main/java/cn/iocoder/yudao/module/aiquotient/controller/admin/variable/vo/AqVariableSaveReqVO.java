package cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数变量新增/修改 Request VO")
@Data
public class AqVariableSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "数据源编号", example = "10")
    private Long datasourceId;

    @Schema(description = "变量名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "current_date")
    @NotEmpty(message = "变量名称不能为空")
    private String name;

    @Schema(description = "类型: 0=静态值 1=API获取", example = "0")
    private Integer type;

    @Schema(description = "静态值", example = "2024-01-01")
    private String staticValue;

    @Schema(description = "API地址", example = "https://api.example.com/value")
    private String apiUrl;

    @Schema(description = "API请求方法", example = "GET")
    private String apiMethod;

    @Schema(description = "API请求头(JSON)")
    private String apiHeaders;

    @Schema(description = "API请求体(JSON)")
    private String apiBody;

    @Schema(description = "值提取路径(JSONPath)", example = "$.data.value")
    private String valuePath;

    @Schema(description = "状态: 0=启用 1=禁用", example = "0")
    private Integer status;

}
