package cn.iocoder.yudao.module.databi.dal.dataobject.permission;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * DataBI 权限 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_permission", autoResultMap = true)
@KeySequence("databi_permission_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatabiPermissionDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 资源类型
     */
    private Integer resourceType;
    /**
     * 资源编号
     */
    private Long resourceId;
    /**
     * 授权类型，如 user / role / dept
     */
    private String grantType;
    /**
     * 授权对象编号
     */
    private Long grantId;
    /**
     * 权限级别，如 view / edit / manage
     */
    private String permissionLevel;

}
