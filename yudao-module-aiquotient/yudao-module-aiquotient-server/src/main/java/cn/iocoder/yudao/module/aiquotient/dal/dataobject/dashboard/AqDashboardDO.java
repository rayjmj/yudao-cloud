package cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 仪表板 DO
 */
@TableName("aq_dashboard")
@KeySequence("aq_dashboard_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqDashboardDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 仪表板名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 布局配置(JSON) */
    private String layoutConfig;
    /** 状态: 0=草稿 1=已发布 */
    private Integer status;

}
