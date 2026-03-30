package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 成本中心 DO
 */
@TableName("erp_cost_center")
@KeySequence("erp_cost_center_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpCostCenterDO extends BaseDO {

    @TableId
    private Long id;
    private String name;
    private String code;
    private Long parentId;
    private Boolean isGroup;
    private Integer status;
    private Integer sort;

}
