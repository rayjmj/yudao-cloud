package cn.iocoder.yudao.module.system.dal.dataobject.dataease;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@TableName(value = "system_dataease_role_mapping")
@KeySequence("system_dataease_role_mapping_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataEaseRoleMappingDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long yudaoRoleId;

    private String dataeaseRoleId;
}
