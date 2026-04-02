package cn.iocoder.yudao.module.system.dal.dataobject.oa;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDate;

@TableName("oa_fixed_asset_record")
@KeySequence("oa_fixed_asset_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OaFixedAssetRecordDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long assetId;
    private Integer operationType;
    private Long operatorId;
    private LocalDate operationDate;
    private String remark;
}
