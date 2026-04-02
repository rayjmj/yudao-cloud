package cn.iocoder.yudao.module.erp.api.sale.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ErpSaleReturnCreateReqDTO {

    @NotNull(message = "客户编号不能为空")
    private Long customerId;

    @NotNull(message = "退货时间不能为空")
    private LocalDateTime returnTime;

    private Long complaintId;

    private String remark;

    @NotNull(message = "退货明细不能为空")
    private List<Item> items;

    @Data
    public static class Item {
        @NotNull(message = "产品编号不能为空")
        private Long productId;

        @NotNull(message = "仓库编号不能为空")
        private Long warehouseId;

        @NotNull(message = "退货数量不能为空")
        private BigDecimal count;

        private Long batchId;

        private BigDecimal productPrice;
    }
}
