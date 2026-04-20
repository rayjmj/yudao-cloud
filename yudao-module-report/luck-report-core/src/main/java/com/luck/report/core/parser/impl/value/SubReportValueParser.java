package com.luck.report.core.parser.impl.value;

import com.luck.report.core.definition.value.ParamMapping;
import com.luck.report.core.definition.value.SubReportValue;
import com.luck.report.core.definition.value.Value;
import org.dom4j.Element;

import java.util.List;

/**
 * 解析 XML 中的 <subreport-value> 节点
 */
public class SubReportValueParser extends ValueParser {

    @Override
    public Value parse(Element element) {
        SubReportValue value = new SubReportValue();
        value.setReportPath(element.attributeValue("report-path"));
        String width = element.attributeValue("width");
        if (width != null && !width.isBlank()) value.setWidth(width);

        // 解析参数映射 <params><map parent-field="x" child-param="y"/></params>
        Element paramsEl = element.element("params");
        if (paramsEl != null) {
            List<Element> maps = paramsEl.elements("map");
            for (Element map : maps) {
                String parentField = map.attributeValue("parent-field");
                String childParam  = map.attributeValue("child-param");
                if (parentField != null && childParam != null) {
                    value.addMapping(new ParamMapping(parentField, childParam));
                }
            }
        }
        return value;
    }
}
