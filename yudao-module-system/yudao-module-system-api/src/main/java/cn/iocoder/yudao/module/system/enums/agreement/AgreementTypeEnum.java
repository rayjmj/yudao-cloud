package cn.iocoder.yudao.module.system.enums.agreement;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 协议类型枚举
 */
@Getter
@AllArgsConstructor
public enum AgreementTypeEnum implements ArrayValuable<String> {

    SOFTWARE_AGREEMENT("software_agreement", "软件许可及服务协议"),
    PRIVACY_POLICY("privacy_policy", "隐私政策"),
    PRIVACY_CONTACTS("privacy_contacts", "联系人权限"),
    PRIVACY_INFO("privacy_info", "个人信息与权限"),
    PRIVACY_COLLECTION("privacy_collection", "个人信息收集清单"),
    PRIVACY_THIRD_PARTY("privacy_third_party", "第三方信息共享清单");

    public static final String[] TYPES = Arrays.stream(values()).map(AgreementTypeEnum::getType).toArray(String[]::new);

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
        return TYPES;
    }

    public static AgreementTypeEnum getByType(String type) {
        return Arrays.stream(values()).filter(e -> e.getType().equals(type)).findFirst().orElse(null);
    }
}
