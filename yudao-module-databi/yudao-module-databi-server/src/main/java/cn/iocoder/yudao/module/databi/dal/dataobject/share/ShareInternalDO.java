package cn.iocoder.yudao.module.databi.dal.dataobject.share;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DataBI 内部分享 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_share_internal", autoResultMap = true)
@KeySequence("databi_share_internal_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareInternalDO extends TenantBaseDO {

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
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

}
