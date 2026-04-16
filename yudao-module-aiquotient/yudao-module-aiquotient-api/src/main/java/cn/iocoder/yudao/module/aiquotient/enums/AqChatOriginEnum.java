package cn.iocoder.yudao.module.aiquotient.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * AiQuotient 会话来源枚举
 */
@Getter
@AllArgsConstructor
public enum AqChatOriginEnum {

    PAGE(0, "页面"),
    EMBEDDED(1, "嵌入式"),
    MCP(2, "MCP"),
    ;

    private final int origin;
    private final String name;

}
