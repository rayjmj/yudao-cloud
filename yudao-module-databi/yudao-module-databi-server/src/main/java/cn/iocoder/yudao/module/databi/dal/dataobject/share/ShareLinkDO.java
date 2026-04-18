package cn.iocoder.yudao.module.databi.dal.dataobject.share;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DataBI 分享链接 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_share_link", autoResultMap = true)
@KeySequence("databi_share_link_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareLinkDO extends TenantBaseDO {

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
     * 分享令牌
     */
    private String token;
    /**
     * 访问密码
     */
    private String password;
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    /**
     * 是否启用
     */
    private Boolean enabled;

}
