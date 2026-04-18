package cn.iocoder.yudao.module.databi.dal.dataobject.audit;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DataBI 审计日志 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_audit_log", autoResultMap = true)
@KeySequence("databi_audit_log_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDO implements Serializable {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 用户昵称
     */
    private String userNickname;
    /**
     * 资源类型
     */
    private String resourceType;
    /**
     * 资源编号
     */
    private Long resourceId;
    /**
     * 资源名称
     */
    private String resourceName;
    /**
     * 操作
     */
    private String action;
    /**
     * 详情
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> detail;
    /**
     * IP 地址
     */
    private String ip;
    /**
     * 用户代理
     */
    private String userAgent;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 租户编号
     */
    private Long tenantId;

}
