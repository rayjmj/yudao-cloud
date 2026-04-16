package cn.iocoder.yudao.module.aiquotient.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * AiQuotient 图表类型枚举
 */
@Getter
@AllArgsConstructor
public enum AqChartTypeEnum {

    TABLE("table", "数据表格"),
    COLUMN("column", "柱状图"),
    BAR("bar", "条形图"),
    LINE("line", "折线图"),
    PIE("pie", "饼图"),
    ;

    private final String type;
    private final String name;

}
