package cn.iocoder.yudao.module.crm.dal.dataobject.marketing;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * CRM 试戴片/样品库存 DO
 *
 * @author yudao
 */
@TableName(value = "marketing_demo_stock")
@KeySequence("marketing_demo_stock_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingDemoStockDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 产品编号 → erp_product.id
     */
    private Long productId;
    /**
     * 参数规格（BC/DIA/Power，JSON）
     */
    private String specParams;
    /**
     * 数量
     */
    private Integer quantity;
    /**
     * 存放位置类型：1-公司 2-已铺到医院
     */
    private Integer locationType;
    /**
     * 铺货到的医院（locationType=2时）
     */
    private Long customerId;

}
