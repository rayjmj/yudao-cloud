package cn.iocoder.yudao.module.databi.controller.admin.dataset.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Schema(description = "管理后台 - 数据集字段保存 Request VO")
@Data
public class DatasetFieldSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "数据集编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "数据集编号不能为空")
    private Long datasetId;

    @Schema(description = "原始字段名", requiredMode = Schema.RequiredMode.REQUIRED, example = "order_amount")
    private String originName;

    @Schema(description = "字段别名", example = "订单金额")
    private String alias;

    @Schema(description = "字段类型", example = "NUMBER")
    private String fieldType;

    @Schema(description = "字段角色(维度/度量)", example = "METRIC")
    private String role;

    @Schema(description = "是否计算字段", example = "false")
    private Boolean isComputed;

    @Schema(description = "计算表达式", example = "price * quantity")
    private String computedExpr;

    @Schema(description = "日期格式", example = "yyyy-MM-dd")
    private String dateFormat;

    @Schema(description = "排序序号", example = "1")
    private Integer ordinal;

    @Schema(description = "分组配置")
    private Map<String, Object> groupConfig;

    @Schema(description = "脱敏规则", example = "PHONE")
    private String desensitizeRule;

}
