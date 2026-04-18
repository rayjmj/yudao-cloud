package cn.iocoder.yudao.module.databi.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DataBI 数据源 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_datasource", autoResultMap = true)
@KeySequence("databi_datasource_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatasourceDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 数据源名称
     */
    private String name;
    /**
     * 数据源类型，如 mysql / postgresql / clickhouse
     */
    private String type;
    /**
     * 主机地址
     */
    private String host;
    /**
     * 端口
     */
    private Integer port;
    /**
     * 数据库名
     */
    private String dbName;
    /**
     * 用户名
     */
    private String username;
    /**
     * 密码
     */
    private String password;
    /**
     * 额外连接参数
     */
    private String extraParams;
    /**
     * 是否启用 SSH 隧道
     */
    private Boolean sshEnabled;
    /**
     * SSH 主机
     */
    private String sshHost;
    /**
     * SSH 端口
     */
    private Integer sshPort;
    /**
     * SSH 用户名
     */
    private String sshUsername;
    /**
     * SSH 密码
     */
    private String sshPassword;
    /**
     * SSH 私钥
     */
    private String sshKey;
    /**
     * 连接池最小值
     */
    private Integer poolMin;
    /**
     * 连接池最大值
     */
    private Integer poolMax;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 最后同步时间
     */
    private LocalDateTime lastSyncTime;
    /**
     * 描述
     */
    private String description;

}
