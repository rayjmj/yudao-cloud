package cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 仪表板组件 DO
 */
@TableName("aq_dashboard_widget")
@KeySequence("aq_dashboard_widget_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqDashboardWidgetDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 仪表板编号 */
    private Long dashboardId;
    /** 问答记录编号 */
    private Long recordId;
    /** 组件类型: chart/table/text 等 */
    private String type;
    /** 组件标题 */
    private String title;
    /** 组件配置(JSON) */
    private String config;
    /** X坐标 */
    private Integer positionX;
    /** Y坐标 */
    private Integer positionY;
    /** 宽度(栅格数) */
    private Integer width;
    /** 高度(栅格数) */
    private Integer height;
    /** 排序 */
    private Integer sort;

}
