package com.luck.report.core.definition.value;

import java.util.ArrayList;
import java.util.List;

/**
 * 子报表单元格值定义
 * XML 格式：
 * <subreport-value report-path="db:员工明细表" width="100%">
 *   <params>
 *     <map parent-field="deptId" child-param="deptId"/>
 *   </params>
 * </subreport-value>
 */
public class SubReportValue implements Value {

    private final ValueType type = ValueType.subreport;

    /** 子报表路径，如 db:员工明细表 */
    private String reportPath;

    /** 子报表宽度（CSS值），默认 100% */
    private String width = "100%";

    /** 参数映射列表 */
    private List<ParamMapping> mappings = new ArrayList<>();

    @Override
    public ValueType getType() { return type; }

    @Override
    public String getValue() { return reportPath; }

    public String getReportPath() { return reportPath; }
    public void setReportPath(String reportPath) { this.reportPath = reportPath; }

    public String getWidth() { return width; }
    public void setWidth(String width) { this.width = width; }

    public List<ParamMapping> getMappings() { return mappings; }
    public void setMappings(List<ParamMapping> mappings) { this.mappings = mappings; }

    public void addMapping(ParamMapping mapping) { this.mappings.add(mapping); }
}
