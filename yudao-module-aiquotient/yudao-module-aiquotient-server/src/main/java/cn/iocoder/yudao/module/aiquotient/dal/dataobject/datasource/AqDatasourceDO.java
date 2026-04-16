package cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 数据源 DO
 */
@TableName("aq_datasource")
@KeySequence("aq_datasource_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqDatasourceDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 数据源名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 数据库类型: mysql/postgresql/oracle/clickhouse/sqlserver/dm/doris */
    private String type;
    /** 主机地址 */
    private String host;
    /** 端口 */
    private Integer port;
    /** 数据库名 */
    private String dbName;
    /** Schema名(PG/Oracle) */
    private String schemaName;
    /** 用户名 */
    private String username;
    /** 密码(加密存储) */
    private String password;
    /** 额外JDBC参数 */
    private String extraParams;
    /** 数据库版本(自动探测) */
    private String dbVersion;
    /** 状态: 0=启用 1=禁用 */
    private Integer status;

}
