package cn.iocoder.yudao.module.erp.controller.admin.quality.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - ERP 检验模板创建/更新 Request VO")
@Data
public class ErpQualityTemplateSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @NotBlank(message = "模板名称不能为空")
    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "适用产品编号")
    private Long productId;

    @Schema(description = "适用品类编号")
    private Long categoryId;

    @NotNull(message = "检验类型不能为空")
    @Schema(description = "检验类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer inspectionType;

    @Schema(description = "状态")
    private Integer status;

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
