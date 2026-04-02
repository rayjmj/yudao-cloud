package cn.iocoder.yudao.module.erp.dal.dataobject.quality;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 检验模板 DO
 *
 * @author yudao
 */
@TableName("erp_quality_template")
@KeySequence("erp_quality_template_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpQualityTemplateDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 模板名称
     */
    private String name;

    /**
     * 适用产品编号（可为空=通用）
     */
    private Long productId;

    /**
     * 适用品类编号
     */
    private Long categoryId;

    /**
     * 检验类型
     * 1-来料IQC 2-出库OQC 3-过程检验
     */
    private Integer inspectionType;

    /**
     * 状态
     * 0-启用 1-停用
     */
    private Integer status;

}
