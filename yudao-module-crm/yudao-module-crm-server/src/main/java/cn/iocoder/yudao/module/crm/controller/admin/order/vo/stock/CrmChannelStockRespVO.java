package cn.iocoder.yudao.module.crm.controller.admin.order.vo.stock;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 渠道库存 Response VO")
@Data
public class CrmChannelStockRespVO {

    @Schema(description = "库存ID", example = "1")
    private Long id;

    @Schema(description = "渠道ID", example = "1024")
    private Long channelId;

    @Schema(description = "渠道名称", example = "渠道A")
    private String channelName;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "产品名称", example = "隐形眼镜")
    private String productName;

    @Schema(description = "产品编号", example = "P001")
    private String productNo;

    @Schema(description = "规格类型", example = "日抛")
    private String specType;

    @Schema(description = "批号", example = "B001")
    private String batchNo;

    @Schema(description = "基本单位", example = "片")
    private String baseUnit;

    @Schema(description = "库存数量", example = "100")
    private Integer stockQuantity;

    @Schema(description = "可用数量", example = "80")
    private Integer availableQuantity;

    @Schema(description = "锁定数量", example = "20")
    private Integer lockedQuantity;

    @Schema(description = "生产日期")
    private LocalDate productionDate;

    @Schema(description = "有效期限")
    private LocalDate expiryDate;

    @Schema(description = "仓库位置", example = "A-01-01")
    private String warehouseLocation;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
