package cn.iocoder.yudao.module.crm.controller.admin.order.vo.scan;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 扫码记录 Response VO")
@Data
public class CrmScanRecordRespVO {

    @Schema(description = "记录ID", example = "1")
    private Long id;

    @Schema(description = "单据编号", example = "SM202401010001")
    private String recordNo;

    @Schema(description = "单据状态", example = "1")
    private Integer recordStatus;

    @Schema(description = "扫码时间")
    private LocalDateTime scanTime;

    @Schema(description = "出库渠道", example = "渠道A")
    private String outboundChannel;

    @Schema(description = "扫码日期")
    private LocalDate scanDate;

    @Schema(description = "已确内容", example = "已确认")
    private String confirmedContent;

    @Schema(description = "品类", example = "隐形眼镜")
    private String productCategory;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "商品名称", example = "隐形眼镜")
    private String productName;

    @Schema(description = "商品编码", example = "P001")
    private String productNo;

    @Schema(description = "规格型号", example = "日抛")
    private String specModel;

    @Schema(description = "业务类型", example = "出库")
    private String businessType;

    @Schema(description = "二维码内容", example = "xxx")
    private String qrCode;

    @Schema(description = "扫码类型", example = "1")
    private Integer scanType;

    @Schema(description = "扫码数量", example = "10")
    private Integer scanQuantity;

    @Schema(description = "扫码人ID", example = "1")
    private Long scanUserId;

    @Schema(description = "扫码人名称", example = "张三")
    private String scanUserName;

    @Schema(description = "原单号", example = "DD202401010001")
    private String originalNo;

    @Schema(description = "扫码位置", example = "仓库A")
    private String location;

    @Schema(description = "备注", example = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
