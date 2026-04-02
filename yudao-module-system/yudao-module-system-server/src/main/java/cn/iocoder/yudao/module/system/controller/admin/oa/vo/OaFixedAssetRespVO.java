package cn.iocoder.yudao.module.system.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "固定资产 Response VO")
@Data
public class OaFixedAssetRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "资产编号")
    private String assetNo;
    @Schema(description = "资产名称")
    private String assetName;
    @Schema(description = "资产类别", example = "1")
    private Integer category;
    @Schema(description = "原值")
    private BigDecimal originalValue;
    @Schema(description = "净值")
    private BigDecimal netValue;
    @Schema(description = "购置日期")
    private LocalDate purchaseDate;
    @Schema(description = "使用年限")
    private Integer usefulLife;
    @Schema(description = "保管人ID")
    private Long custodianId;
    @Schema(description = "存放地点")
    private String location;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
