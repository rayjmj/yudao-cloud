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
 * DataEase 审计日志
 */
@TableName(value = "system_dataease_audit_log")
@KeySequence("system_dataease_audit_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataEaseAuditLogDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 事件详情
     */
    private String detail;
}
