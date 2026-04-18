package cn.iocoder.yudao.module.databi.dal.dataobject.screen;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.Map;

/**
 * DataBI 大屏组件 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_screen_component", autoResultMap = true)
@KeySequence("databi_screen_component_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScreenComponentDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 大屏编号
     *
     * 关联 {@link ScreenDO#getId()}
     */
    private Long screenId;
    /**
     * 组件类型
     */
    private String componentType;
    /**
     * 图表编号
     */
    private Long chartId;
    /**
     * 标题
     */
    private String title;
    /**
     * X 坐标
     */
    private Integer posX;
    /**
     * Y 坐标
     */
    private Integer posY;
    /**
     * 宽度
     */
    private Integer width;
    /**
     * 高度
     */
    private Integer height;
    /**
     * 旋转角度
     */
    private Integer rotation;
    /**
     * 层级
     */
    private Integer zIndex;
    /**
     * 分组编号
     */
    private Long groupId;
    /**
     * 是否锁定
     */
    private Boolean locked;
    /**
     * 是否隐藏
     */
    private Boolean hidden;
    /**
     * 组件配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> config;
    /**
     * 样式配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> styleConfig;
    /**
     * 动画配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> animationConfig;
    /**
     * 排序序号
     */
    private Integer ordinal;

}
