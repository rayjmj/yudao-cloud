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

/**
 * DataEase 数据权限过滤配置（系统变量 ID 存库，同步系统变量后自动写入）
 */
@TableName(value = "system_dataease_data_filter")
@KeySequence("system_dataease_data_filter_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataEaseDataFilterDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 是否启用 */
    private Boolean enabled;

    private String deptIdVariableId;
    private String dataScopeVariableId;
    private String dataScopeDeptIdsVariableId;
    private String userIdVariableId;
}
