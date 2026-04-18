package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 审计日志操作类型枚举
 */
@Getter
@AllArgsConstructor
public enum AuditActionEnum implements ArrayValuable<String> {

    CREATE("create", "创建"),
    UPDATE("update", "更新"),
    DELETE("delete", "删除"),
    PUBLISH("publish", "发布"),
    SHARE("share", "分享"),
    EXPORT("export", "导出"),
    QUERY("query", "查询"),
    LOGIN("login", "登录"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(AuditActionEnum::getType).toArray(String[]::new);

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
