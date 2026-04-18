package cn.iocoder.yudao.module.databi.dal.dataobject.chart;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * DataBI 图表 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_chart", autoResultMap = true)
@KeySequence("databi_chart_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChartDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 图表名称
     */
    private String name;
    /**
     * 图表类型，如 bar / line / pie / table
     */
    private String chartType;
    /**
     * 数据集编号
     *
     * 关联 {@link DatasetDO#getId()}
     */
    private Long datasetId;
    /**
     * 维度配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> dimensions;
    /**
     * 指标配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> metrics;
    /**
     * 过滤条件
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> filters;
    /**
     * 排序配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> sorts;
    /**
     * 样式配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> styleConfig;
    /**
     * 自定义 ECharts 选项
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> customOption;
    /**
     * 参考线配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> referenceLines;
    /**
     * 条件样式配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> conditionalStyles;
    /**
     * 空值处理方式
     */
    private String nullHandling;
    /**
     * 自动刷新间隔（秒）
     */
    private Integer refreshInterval;
    /**
     * 下钻字段配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> drillFields;
    /**
     * 联动配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> linkageConfig;
    /**
     * 结果行数限制
     */
    private Integer resultLimit;
    /**
     * 文件夹编号
     */
    private Long folderId;

}
