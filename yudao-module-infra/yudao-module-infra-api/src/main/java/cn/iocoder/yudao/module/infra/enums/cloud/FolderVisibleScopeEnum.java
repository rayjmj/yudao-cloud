package cn.iocoder.yudao.module.infra.enums.cloud;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件夹可见范围枚举
 */
@Getter
@AllArgsConstructor
public enum FolderVisibleScopeEnum {

    DEPT_ALL(1, "全部门可见"),
    SPECIFIC_USERS(2, "指定人员可见"),
    CREATOR_ONLY(3, "仅创建者可见");

    /**
     * 可见范围
     */
    private final Integer scope;
    /**
     * 描述
     */
    private final String desc;

    public static FolderVisibleScopeEnum valueOf(Integer scope) {
        if (scope == null) {
            return null;
        }
        for (FolderVisibleScopeEnum value : values()) {
            if (value.getScope().equals(scope)) {
                return value;
            }
        }
        return null;
    }

}
