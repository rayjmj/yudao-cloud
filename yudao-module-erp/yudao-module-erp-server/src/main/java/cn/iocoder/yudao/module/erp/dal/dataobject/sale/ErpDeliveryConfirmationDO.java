package cn.iocoder.yudao.module.erp.dal.dataobject.sale;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ERP 签收确认 DO
 */
@TableName("erp_delivery_confirmation")
@KeySequence("erp_delivery_confirmation_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpDeliveryConfirmationDO extends BaseDO {

    @TableId
    private Long id;
    /** 签收确认单号 */
    private String confirmationNo;
    /** 销售出库单ID */
    private Long saleOutId;
    /** 客户ID */
    private Long customerId;
    /** 经销商ID */
    private Long dealerId;
    /** 签收令牌(唯一，用于H5签收) */
    private String confirmationToken;
    /** 签收时间 */
    private LocalDateTime confirmTime;
    /** 签收方式：1-H5签收 2-销售代确认 */
    private Integer confirmMethod;
    /** 签收人姓名 */
    private String signerName;
    /** 签收人电话 */
    private String signerPhone;
    /** 签收照片JSON */
    private String photoUrls;
    /** 账期天数 */
    private Integer creditTermDays;
    /** 应收日(签收日+账期) */
    private LocalDate dueDate;
    /** 状态：0-待签收 1-已签收 2-已过期 */
    private Integer status;
    /** 备注 */
    private String remark;
}
