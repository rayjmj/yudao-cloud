package cn.iocoder.yudao.module.crm.controller.admin.order.vo.inbound;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 渠道入库 Response VO")
@Data
public class CrmChannelInboundRespVO {

    @Schema(description = "入库ID", example = "1")
    private Long id;

    @Schema(description = "单据编号", example = "RK202401010001")
    private String inboundNo;

    @Schema(description = "外采渠道", example = "供应商A")
    private String externalChannel;

    @Schema(description = "入库渠道ID", example = "1024")
    private Long channelId;

    @Schema(description = "入库渠道名称", example = "渠道A")
    private String channelName;

    @Schema(description = "入库类型", example = "1")
    private Integer inboundType;

    @Schema(description = "入库方向", example = "入")
    private String inboundDirection;

    @Schema(description = "入库日期")
    private LocalDate inboundDate;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "商品名称", example = "隐形眼镜")
    private String productName;

    @Schema(description = "商品编码", example = "P001")
    private String productNo;

    @Schema(description = "规格型号", example = "日抛")
    private String specModel;

    @Schema(description = "入库数量", example = "100")
    private Integer totalQuantity;

    @Schema(description = "单位", example = "片")
    private String productUnit;

    @Schema(description = "出库单号", example = "CK202401010001")
    private String outboundNo;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
