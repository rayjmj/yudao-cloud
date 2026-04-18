package cn.iocoder.yudao.module.databi.dal.dataobject.theme;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;

/**
 * DataBI 主题 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_theme", autoResultMap = true)
@KeySequence("databi_theme_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThemeDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 主题名称
     */
    private String name;
    /**
     * 主题类型
     */
    private String type;
    /**
     * Logo 地址
     */
    private String logoUrl;
    /**
     * 登录背景图地址
     */
    private String loginBgUrl;
    /**
     * 主色
     */
    private String primaryColor;
    /**
     * 导航样式
     */
    private String navStyle;
    /**
     * 图表配色方案
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> chartColorScheme;
    /**
     * 自定义 CSS
     */
    private String customCss;
    /**
     * 是否激活
     */
    private Boolean isActive;

}
