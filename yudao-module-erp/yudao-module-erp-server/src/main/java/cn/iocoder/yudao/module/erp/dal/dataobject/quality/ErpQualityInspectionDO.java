package cn.iocoder.yudao.module.erp.dal.dataobject.quality;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ERP 检验单 DO
 *
 * @author yudao
 */
@TableName("erp_quality_inspection")
@KeySequence("erp_quality_inspection_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpQualityInspectionDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 检验单号
     */
    private String inspectionNo;

    /**
     * 检验类型
     * 1-来料IQC 2-出库OQC
     */
    private Integer inspectionType;

    /**
     * 检验模板编号
     */
    private Long templateId;

    /**
     * 关联业务类型：purchase_in / sale_out
     */
    private String bizType;

    /**
     * 关联业务单据ID
     */
    private Long bizId;

    /**
     * 批次编号
     */
    private Long batchId;

    /**
     * 产品编号
     */
    private Long productId;

    /**
     * 检验数量
     */
    private BigDecimal quantity;

    /**
     * 抽样数量
     */
    private BigDecimal sampleQuantity;

    /**
     * 检验员
     */
    private Long inspectorId;

    /**
     * 检验时间
     */
    private LocalDateTime inspectionDate;

    /**
     * 检验结果
     * 0-待检 1-合格 2-不合格 3-让步接收
     */
    private Integer result;

    /**
     * 备注
     */
    private String remark;

}
