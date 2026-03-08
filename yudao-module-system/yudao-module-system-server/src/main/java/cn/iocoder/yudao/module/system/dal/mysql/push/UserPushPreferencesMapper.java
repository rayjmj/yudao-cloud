package cn.iocoder.yudao.module.system.dal.mysql.push;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.push.UserPushPreferencesDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserPushPreferencesMapper extends BaseMapperX<UserPushPreferencesDO> {

    default UserPushPreferencesDO selectByUserIdAndUserType(Long userId, Integer userType) {
        return selectOne(new LambdaQueryWrapperX<UserPushPreferencesDO>()
                .eq(UserPushPreferencesDO::getUserId, userId)
                .eq(UserPushPreferencesDO::getUserType, userType));
    }
}
