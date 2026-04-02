package cn.iocoder.yudao.module.erp.controller.admin.quality.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 检验单 Response VO")
@Data
public class ErpQualityInspectionRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "检验单号")
    private String inspectionNo;

    @Schema(description = "检验类型")
    private Integer inspectionType;

    @Schema(description = "检验模板编号")
    private Long templateId;

    @Schema(description = "模板名称")
    private String templateName;

    @Schema(description = "关联业务类型")
    private String bizType;

    @Schema(description = "关联业务单据ID")
    private Long bizId;

    @Schema(description = "批次编号")
    private Long batchId;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "检验数量")
    private BigDecimal quantity;

    @Schema(description = "抽样数量")
    private BigDecimal sampleQuantity;

    @Schema(description = "检验员")
    private Long inspectorId;

    @Schema(description = "检验员姓名")
    private String inspectorName;

    @Schema(description = "检验时间")
    private LocalDateTime inspectionDate;

    @Schema(description = "检验结果")
    private Integer result;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "检验明细")
    private List<Item> items;

    @Data
    public static class Item {
        private Long id;
        private Long templateItemId;
        private String itemName;
        private String standard;
        private String actualValue;
        private Integer result;
        private String remark;
    }

}
