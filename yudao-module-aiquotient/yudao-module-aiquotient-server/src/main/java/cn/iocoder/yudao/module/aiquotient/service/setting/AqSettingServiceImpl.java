package cn.iocoder.yudao.module.aiquotient.service.setting;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.setting.AqSettingDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.setting.AqSettingMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * 智能问数 系统设置 Service 实现类
 */
@Service
@Validated
@Slf4j
public class AqSettingServiceImpl implements AqSettingService {

    @Resource
    private AqSettingMapper settingMapper;

    @Override
    public AqSettingDO getByKey(String key) {
        return settingMapper.selectByKey(key);
    }

    @Override
    public String getValue(String key, String defaultValue) {
        AqSettingDO setting = settingMapper.selectByKey(key);
        if (setting == null) {
            return defaultValue;
        }
        return setting.getSettingValue();
    }

    @Override
    public void saveSetting(String key, String value, String description) {
        AqSettingDO existing = settingMapper.selectByKey(key);
        if (existing != null) {
            // 更新
            existing.setSettingValue(value);
            if (description != null) {
                existing.setDescription(description);
            }
            settingMapper.updateById(existing);
        } else {
            // 新增
            AqSettingDO setting = AqSettingDO.builder()
                    .settingKey(key)
                    .settingValue(value)
                    .description(description)
                    .build();
            settingMapper.insert(setting);
        }
    }

    @Override
    public List<AqSettingDO> getAll() {
        return settingMapper.selectList();
    }

}
