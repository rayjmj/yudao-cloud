package cn.iocoder.yudao.module.bpm.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Schema(description = "费用报销保存 Request VO")
@Data
public class BpmOaExpenseSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "报销类型：1-差旅 2-交通 3-餐饮 4-办公用品 5-业务招待 6-通讯 7-其他", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "报销类型不能为空")
    private Integer expenseType;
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
    @Schema(description = "事由说明", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "事由说明不能为空")
    private String description;
    @Schema(description = "附件")
    private String attachmentUrls;
    @Schema(description = "报销明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "报销明细不能为空")
    @Valid
    private List<Item> items;
    @Schema(description = "发起人自选审批人 Map")
    private Map<String, List<Long>> startUserSelectAssignees;

    @Data
    public static class Item {
        @Schema(description = "费用发生日期", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "费用发生日期不能为空")
        private LocalDate expenseDate;
        @Schema(description = "费用类别", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "费用类别不能为空")
        private String category;
        @Schema(description = "金额", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "金额不能为空")
        private BigDecimal amount;
        @Schema(description = "发票号码")
        private String invoiceNo;
        @Schema(description = "发票类型：1-增值税专用 2-增值税普通 3-电子发票 4-其他")
        private Integer invoiceType;
        @Schema(description = "税额")
        private BigDecimal taxAmount;
        @Schema(description = "备注")
        private String remark;
    }
}
