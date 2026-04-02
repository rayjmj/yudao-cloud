package cn.iocoder.yudao.module.erp.dal.dataobject.quality;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 检验单明细 DO
 *
 * @author yudao
 */
@TableName("erp_quality_inspection_item")
@KeySequence("erp_quality_inspection_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpQualityInspectionItemDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 检验单编号
     */
    private Long inspectionId;

    /**
     * 检验模板项编号
     */
    private Long templateItemId;

    /**
     * 实测值
     */
    private String actualValue;

    /**
     * 检验结果
     * 0-合格 1-不合格
     */
    private Integer result;

    /**
     * 备注
     */
    private String remark;

}
