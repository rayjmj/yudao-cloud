package cn.iocoder.yudao.module.crm.dal.dataobject.compliance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * CRM UDI 追溯 DO
 *
 * @author yudao
 */
@TableName("compliance_udi_trace")
@KeySequence("compliance_udi_trace_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceUdiTraceDO extends BaseDO {

    /**
     * 主键编号
     */
    @TableId
    private Long id;

    /**
     * 产品编号
     *
     * 关联 CrmProductDO 的 id 字段
     */
    private Long productId;

    /**
     * UDI 码
     */
    private String udiCode;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 序列号
     */
    private String serialNo;

    /**
     * 生产日期
     */
    private LocalDate manufactureDate;

    /**
     * 有效期至
     */
    private LocalDate expiryDate;

    /**
     * 供应商编号
     *
     * 关联 ErpSupplierDO 的 id 字段
     */
    private Long supplierId;

    /**
     * 经销商编号（CRM 客户）
     *
     * 关联 CrmCustomerDO 的 id 字段，为经销商类型
     */
    private Long dealerId;

    /**
     * 医院客户编号
     *
     * 关联 CrmCustomerDO 的 id 字段，为医院类型
     */
    private Long customerId;

    /**
     * 销售订单编号
     */
    private Long saleOrderId;

    /**
     * 出库单编号
     */
    private Long stockOutId;

    /**
     * 追溯状态
     *
     * 1-在库 2-已出库 3-已到院 4-已召回
     */
    private Integer traceStatus;

}
