package cn.iocoder.yudao.module.report.dal.dataobject.lreport;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@TableName(value = "lreport_share", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LreportShareDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 报表模板ID */
    private Long templateId;

    /** 分享 token（UUID） */
    private String token;

    /** 访问密码（BCrypt，null=无密码） */
    private String password;

    /** 过期时间（null=永不过期） */
    private LocalDateTime expireTime;

    /** 固定参数（JSON，后端强制注入） */
    @com.baomidou.mybatisplus.annotation.TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Map<String, Object> fixedParams;

    /** 累计访问次数 */
    private Integer viewCount;
}
