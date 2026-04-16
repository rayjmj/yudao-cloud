package cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数嵌入式助手新增/修改 Request VO")
@Data
public class AqEmbeddedSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "助手名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "客服助手")
    @NotEmpty(message = "助手名称不能为空")
    private String name;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "模型编号", example = "1")
    private Long modelId;

    @Schema(description = "允许域名(逗号分隔)", example = "example.com,test.com")
    private String domains;

    @Schema(description = "欢迎语", example = "你好，请问有什么可以帮助您？")
    private String welcomeMsg;

    @Schema(description = "Logo地址", example = "https://example.com/logo.png")
    private String logoUrl;

    @Schema(description = "主题色", example = "#1890ff")
    private String themeColor;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
