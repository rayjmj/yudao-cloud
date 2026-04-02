package cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - ERP 仓库库位新增/修改 Request VO")
@Data
public class ErpWarehouseLocationSaveReqVO {

    @Schema(description = "库位编号", example = "1")
    private Long id;

    @Schema(description = "仓库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "库位编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "WH01-A-01-3")
    @NotEmpty(message = "库位编码不能为空")
    private String locationCode;

    @Schema(description = "库位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "A区1号架3层")
    @NotEmpty(message = "库位名称不能为空")
    private String locationName;

    @Schema(description = "库区编码", example = "A")
    private String areaCode;

    @Schema(description = "货架编码", example = "01")
    private String shelfCode;

    @Schema(description = "层数", example = "3")
    private Integer level;

    @Schema(description = "温控类型：1-常温 2-阴凉 3-冷藏 4-冷冻", example = "1")
    private Integer temperature;

    @Schema(description = "最大容量", example = "1000")
    private BigDecimal capacity;

    @Schema(description = "开启状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "开启状态不能为空")
    @InEnum(CommonStatusEnum.class)
    private Integer status;

    @Schema(description = "备注", example = "阴凉区域，温度15-20度")
    private String remark;

}
