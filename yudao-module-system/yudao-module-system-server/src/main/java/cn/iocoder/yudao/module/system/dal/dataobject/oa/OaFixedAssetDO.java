package cn.iocoder.yudao.module.system.dal.dataobject.oa;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("oa_fixed_asset")
@KeySequence("oa_fixed_asset_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OaFixedAssetDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String assetNo;
    private String assetName;
    private Integer category;
    private BigDecimal originalValue;
    private BigDecimal netValue;
    private LocalDate purchaseDate;
    private Integer usefulLife;
    private Long custodianId;
    private String location;
    private Integer status;
}
