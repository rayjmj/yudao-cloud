package cn.iocoder.yudao.module.aiquotient.service.setting;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.setting.AqSettingDO;

import java.util.List;

/**
 * 智能问数 系统设置 Service 接口
 */
public interface AqSettingService {

    /**
     * 根据 key 获取设置
     *
     * @param key 设置键
     * @return 设置
     */
    AqSettingDO getByKey(String key);

    /**
     * 获取设置值，不存在时返回默认值
     *
     * @param key          设置键
     * @param defaultValue 默认值
     * @return 设置值
     */
    String getValue(String key, String defaultValue);

    /**
     * 保存设置（存在则更新，不存在则创建）
     *
     * @param key         设置键
     * @param value       设置值
     * @param description 描述
     */
    void saveSetting(String key, String value, String description);

    /**
     * 获取全部设置列表
     *
     * @return 设置列表
     */
    List<AqSettingDO> getAll();

}
