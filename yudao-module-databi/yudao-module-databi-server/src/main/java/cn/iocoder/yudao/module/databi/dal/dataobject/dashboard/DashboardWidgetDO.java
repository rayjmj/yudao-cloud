package cn.iocoder.yudao.module.databi.dal.dataobject.dashboard;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.chart.ChartDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.Map;

/**
 * DataBI 仪表盘组件 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_dashboard_widget", autoResultMap = true)
@KeySequence("databi_dashboard_widget_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardWidgetDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 仪表盘编号
     *
     * 关联 {@link DashboardDO#getId()}
     */
    private Long dashboardId;
    /**
     * 组件类型，如 chart / text / filter / image
     */
    private String widgetType;
    /**
     * 图表编号
     *
     * 关联 {@link ChartDO#getId()}
     */
    private Long chartId;
    /**
     * 组件标题
     */
    private String title;
    /**
     * 网格 X 坐标
     */
    private Integer gridX;
    /**
     * 网格 Y 坐标
     */
    private Integer gridY;
    /**
     * 网格宽度
     */
    private Integer gridW;
    /**
     * 网格高度
     */
    private Integer gridH;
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
     * 排序序号
     */
    private Integer ordinal;

}
