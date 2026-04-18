package cn.iocoder.yudao.module.databi.dal.dataobject.plugin;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.Map;

/**
 * DataBI 插件 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_plugin", autoResultMap = true)
@KeySequence("databi_plugin_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluginDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 插件名称
     */
    private String name;
    /**
     * 插件类型
     */
    private String type;
    /**
     * 类名
     */
    private String className;
    /**
     * 版本
     */
    private String version;
    /**
     * 配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> config;
    /**
     * JAR 包地址
     */
    private String jarUrl;
    /**
     * 是否启用
     */
    private Boolean enabled;

}
