package cn.iocoder.yudao.module.erp.controller.admin.quality.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - ERP 检验单创建/更新 Request VO")
@Data
public class ErpQualityInspectionSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @NotNull(message = "检验类型不能为空")
    @Schema(description = "检验类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer inspectionType;

    @Schema(description = "检验模板编号")
    private Long templateId;

    @Schema(description = "关联业务类型")
    private String bizType;

    @Schema(description = "关联业务单据ID")
    private Long bizId;

    @Schema(description = "批次编号")
    private Long batchId;

    @NotNull(message = "产品不能为空")
    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @Schema(description = "检验数量")
    private BigDecimal quantity;

    @Schema(description = "抽样数量")
    private BigDecimal sampleQuantity;

    @Schema(description = "检验员")
    private Long inspectorId;

    @Schema(description = "检验结果")
    private Integer result;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "检验明细")
    private List<Item> items;

    @Data
    public static class Item {
        private Long id;
        private Long templateItemId;
        private String actualValue;
        private Integer result;
        private String remark;
    }

}
