package cn.iocoder.yudao.module.erp.dal.dataobject.quality;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 检验模板项 DO
 *
 * @author yudao
 */
@TableName("erp_quality_template_item")
@KeySequence("erp_quality_template_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpQualityTemplateItemDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 检验模板编号
     */
    private Long templateId;

    /**
     * 检验项名称
     */
    private String itemName;

    /**
     * 标准值/标准描述
     */
    private String standard;

    /**
     * 检验方法
     */
    private String method;

    /**
     * 是否必检
     */
    private Boolean isRequired;

    /**
     * 排序
     */
    private Integer sort;

}
