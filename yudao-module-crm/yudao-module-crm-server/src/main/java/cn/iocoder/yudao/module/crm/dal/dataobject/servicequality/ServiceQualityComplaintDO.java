package cn.iocoder.yudao.module.crm.dal.dataobject.servicequality;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * CRM 质量投诉 DO
 *
 * @author yudao
 */
@TableName(value = "service_quality_complaint")
@KeySequence("service_quality_complaint_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceQualityComplaintDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 投诉编号
     */
    private String complaintNo;
    /**
     * 来源：1-经销商 2-医院
     */
    private Integer sourceType;
    /**
     * 来源ID（经销商ID或客户ID）
     */
    private Long sourceId;
    /**
     * 产品编号 → erp_product.id
     */
    private Long productId;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 类型：1-产品质量 2-包装问题 3-运输损坏
     */
    private Integer complaintType;
    /**
     * 问题描述
     */
    private String description;
    /**
     * 图片/附件（JSON）
     */
    private String fileUrls;
    /**
     * BPM处理流程
     */
    private String processInstanceId;
    /**
     * 处理结果：1-换货 2-退款 3-赔偿 4-无效投诉
     */
    private Integer handleResult;
    /**
     * 关联ERP退货单
     */
    private Long erpReturnId;
    /**
     * 关联ERP赔偿付款单
     */
    private Long erpPaymentId;
    /**
     * 状态：0-待处理 1-处理中 2-已关闭
     */
    private Integer status;

}
