package cn.iocoder.yudao.module.bpm.dal.dataobject.oa;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("bpm_oa_payment_request")
@KeySequence("bpm_oa_payment_request_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmOaPaymentRequestDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long userId;
    private String requestNo;
    private Integer paymentType;
    private String payeeName;
    private String payeeBank;
    private String payeeAccount;
    private BigDecimal amount;
    private Long deptId;
    private Long costCenterId;
    private Long accountId;
    private String contractNo;
    private Long purchaseOrderId;
    private Boolean invoiceReceived;
    private LocalDate expectedDate;
    private String description;
    private String attachmentUrls;
    private String processInstanceId;
    private Integer status;
    private Long budgetFreezeId;
    private Long paymentId;
}
