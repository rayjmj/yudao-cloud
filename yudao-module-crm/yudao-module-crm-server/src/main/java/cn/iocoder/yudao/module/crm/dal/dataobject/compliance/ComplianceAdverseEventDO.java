package cn.iocoder.yudao.module.crm.dal.dataobject.compliance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * CRM 不良事件 DO
 *
 * @author yudao
 */
@TableName("compliance_adverse_event")
@KeySequence("compliance_adverse_event_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceAdverseEventDO extends BaseDO {

    /**
     * 主键编号
     */
    @TableId
    private Long id;

    /**
     * 事件编号
     */
    private String eventNo;

    /**
     * 产品编号
     *
     * 关联 CrmProductDO 的 id 字段
     */
    private Long productId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 来源类型
     *
     * 1-经销商 2-医院
     */
    private Integer sourceType;

    /**
     * 来源编号
     *
     * 关联 CrmCustomerDO 的 id 字段（经销商或医院）
     */
    private Long sourceId;

    /**
     * 事件描述
     */
    private String description;

    /**
     * 严重程度
     *
     * 1-一般 2-严重 3-危急
     */
    private Integer severity;

    /**
     * 审批流程实例编号
     *
     * 关联 BpmProcessInstanceDO 的 id 字段
     */
    private String processInstanceId;

    /**
     * 是否触发召回
     */
    private Boolean triggerRecall;

    /**
     * 国家药监局上报状态
     *
     * 0-未上报 1-已上报 2-反馈已收
     */
    private Integer nmpaReportStatus;

    /**
     * 审批状态
     *
     * 0-草稿 1-审批中 2-已通过 3-已驳回
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

}
