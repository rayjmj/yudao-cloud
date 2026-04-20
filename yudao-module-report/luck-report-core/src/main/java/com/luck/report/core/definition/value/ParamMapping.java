package com.luck.report.core.definition.value;

/**
 * 主子报表参数映射：主报表字段 → 子报表参数名
 */
public class ParamMapping {
    /** 主报表当前行的字段名 */
    private String parentField;
    /** 子报表接收的参数名 */
    private String childParam;

    public ParamMapping() {}
    public ParamMapping(String parentField, String childParam) {
        this.parentField = parentField;
        this.childParam = childParam;
    }

    public String getParentField() { return parentField; }
    public void setParentField(String parentField) { this.parentField = parentField; }
    public String getChildParam() { return childParam; }
    public void setChildParam(String childParam) { this.childParam = childParam; }
}
