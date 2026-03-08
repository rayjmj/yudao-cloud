package cn.iocoder.yudao.module.system.dal.mysql.push;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.push.PushTokenDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PushTokenMapper extends BaseMapperX<PushTokenDO> {

    default PushTokenDO selectByUserIdAndUserTypeAndPlatform(Long userId, Integer userType, String platform) {
        return selectOne(new LambdaQueryWrapperX<PushTokenDO>()
                .eq(PushTokenDO::getUserId, userId)
                .eq(PushTokenDO::getUserType, userType)
                .eq(PushTokenDO::getPlatform, platform));
    }

    default List<PushTokenDO> selectListByUserIdAndUserType(Long userId, Integer userType) {
        return selectList(new LambdaQueryWrapperX<PushTokenDO>()
                .eq(PushTokenDO::getUserId, userId)
                .eq(PushTokenDO::getUserType, userType));
    }

    default List<PushTokenDO> selectListByUserType(Integer userType) {
        return selectList(new LambdaQueryWrapperX<PushTokenDO>()
                .eq(PushTokenDO::getUserType, userType)
                .select(PushTokenDO::getUserId));
    }

}
