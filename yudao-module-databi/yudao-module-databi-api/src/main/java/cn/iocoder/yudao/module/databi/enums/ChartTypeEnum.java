package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 图表类型枚举
 */
@Getter
@AllArgsConstructor
public enum ChartTypeEnum implements ArrayValuable<String> {

    BAR("bar", "柱状图"),
    COLUMN("column", "条形图"),
    LINE("line", "折线图"),
    AREA("area", "面积图"),
    PIE("pie", "饼图"),
    DOUGHNUT("doughnut", "环形图"),
    SCATTER("scatter", "散点图"),
    BUBBLE("bubble", "气泡图"),
    STACKED_BAR("stacked_bar", "堆叠柱状图"),
    STACKED_COLUMN("stacked_column", "堆叠条形图"),
    STACKED_LINE("stacked_line", "堆叠折线图"),
    STACKED_AREA("stacked_area", "堆叠面积图"),
    PERCENT_BAR("percent_bar", "百分比柱状图"),
    PERCENT_AREA("percent_area", "百分比面积图"),
    DUAL_AXIS("dual_axis", "双轴图"),
    RADAR("radar", "雷达图"),
    FUNNEL("funnel", "漏斗图"),
    GAUGE("gauge", "仪表盘"),
    TREEMAP("treemap", "矩形树图"),
    SUNBURST("sunburst", "旭日图"),
    SANKEY("sankey", "桑基图"),
    HEATMAP("heatmap", "热力图"),
    WORDCLOUD("wordcloud", "词云图"),
    WATERFALL("waterfall", "瀑布图"),
    BOXPLOT("boxplot", "箱线图"),
    CHINA_MAP("china_map", "中国地图"),
    PROVINCE_MAP("province_map", "省份地图"),
    CUSTOM_GEO_MAP("custom_geo_map", "自定义地图"),
    FLOW_MAP("flow_map", "流向地图"),
    PIVOT_TABLE("pivot_table", "透视表"),
    DETAIL_TABLE("detail_table", "明细表"),
    METRIC_CARD("metric_card", "指标卡"),
    RICH_TEXT("rich_text", "富文本"),
    PROGRESS_BAR("progress_bar", "进度条"),
    KLINE("kline", "K线图"),
    BULLET("bullet", "子弹图"),
    NIGHTINGALE_ROSE("nightingale_rose", "南丁格尔玫瑰图"),
    SYMMETRIC_BAR("symmetric_bar", "对称柱状图"),
    QUADRANT("quadrant", "象限图"),
    INTERVAL_BAR("interval_bar", "区间柱状图"),
    CIRCLE_FILL("circle_fill", "水波图"),
    INDICATOR_TREND("indicator_trend", "指标趋势图"),
    LIQUID_FILL("liquid_fill", "液体填充图"),
    PICTORIAL_BAR("pictorial_bar", "象形柱图"),
    PARALLEL_COORD("parallel_coord", "平行坐标图"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(ChartTypeEnum::getType).toArray(String[]::new);

    /**
     * 类型
     */
    private final String type;
    /**
     * 名称
     */
    private final String name;

    @Override
    public String[] array() {
        return ARRAYS;
    }

}
