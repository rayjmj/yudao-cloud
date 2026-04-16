package cn.iocoder.yudao.module.aiquotient.dal.mysql.setting;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.setting.AqSettingDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 智能问数 系统设置 Mapper
 */
@Mapper
public interface AqSettingMapper extends BaseMapperX<AqSettingDO> {

    default AqSettingDO selectByKey(String settingKey) {
        return selectOne(AqSettingDO::getSettingKey, settingKey);
    }

}
