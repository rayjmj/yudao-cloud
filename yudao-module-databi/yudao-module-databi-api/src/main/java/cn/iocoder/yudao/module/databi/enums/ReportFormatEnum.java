package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 报表输出格式枚举
 */
@Getter
@AllArgsConstructor
public enum ReportFormatEnum implements ArrayValuable<String> {

    PDF("pdf", "PDF"),
    PNG("png", "PNG"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(ReportFormatEnum::getType).toArray(String[]::new);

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
