package cn.iocoder.yudao.module.erp.controller.admin.quality.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 检验模板 Response VO")
@Data
public class ErpQualityTemplateRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "适用产品编号")
    private Long productId;

    @Schema(description = "适用产品名称")
    private String productName;

    @Schema(description = "适用品类编号")
    private Long categoryId;

    @Schema(description = "检验类型")
    private Integer inspectionType;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "检验项列表")
    private List<Item> items;

    @Data
    public static class Item {
        private Long id;
        private String itemName;
        private String standard;
        private String method;
        private Boolean isRequired;
        private Integer sort;
    }

}
