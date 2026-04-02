package cn.iocoder.yudao.module.crm.dal.dataobject.dealer;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("crm_dealer_price_policy")
@KeySequence("crm_dealer_price_policy_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmDealerPricePolicyDO extends BaseDO {

    @TableId
    private Long id;
    private Long dealerId;
    private Long productId;
    private BigDecimal dealerPrice;
    private BigDecimal rebatePercent;
    private LocalDate effectiveDate;
    private LocalDate expiryDate;
}
