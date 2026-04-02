package cn.iocoder.yudao.module.bpm.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "费用报销 Response VO")
@Data
public class BpmOaExpenseRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "报销单号")
    private String expenseNo;
    @Schema(description = "申请人ID")
    private Long userId;
    @Schema(description = "报销类型")
    private Integer expenseType;
    @Schema(description = "总金额")
    private BigDecimal totalAmount;
    @Schema(description = "费用归属部门")
    private Long deptId;
    @Schema(description = "成本中心")
    private Long costCenterId;
    @Schema(description = "费用科目")
    private Long accountId;
    @Schema(description = "关联业务类型")
    private String bizType;
    @Schema(description = "关联业务ID")
    private Long bizId;
    @Schema(description = "事由说明")
    private String description;
    @Schema(description = "附件")
    private String attachmentUrls;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "BPM审批ID")
    private String processInstanceId;
    @Schema(description = "付款单ID")
    private Long paymentId;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "报销明细列表")
    private List<Item> items;

    @Data
    public static class Item {
        @Schema(description = "明细ID")
        private Long id;
        @Schema(description = "费用发生日期")
        private LocalDate expenseDate;
        @Schema(description = "费用类别")
        private String category;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "发票号码")
        private String invoiceNo;
        @Schema(description = "发票类型")
        private Integer invoiceType;
        @Schema(description = "税额")
        private BigDecimal taxAmount;
        @Schema(description = "备注")
        private String remark;
    }
}
