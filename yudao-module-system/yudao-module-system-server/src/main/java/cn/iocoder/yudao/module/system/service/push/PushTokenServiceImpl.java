package cn.iocoder.yudao.module.system.service.push;

import cn.iocoder.yudao.module.system.dal.dataobject.push.PushTokenDO;
import cn.iocoder.yudao.module.system.dal.mysql.push.PushTokenMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * App 推送 Token Service 实现类
 *
 * @author Itabashi
 */
@Service
@Validated
public class PushTokenServiceImpl implements PushTokenService {

    @Resource
    private PushTokenMapper pushTokenMapper;

    @Override
    public void saveOrUpdate(Long userId, Integer userType, String platform, String token) {
        PushTokenDO existing = pushTokenMapper.selectByUserIdAndUserTypeAndPlatform(userId, userType, platform);
        if (existing != null) {
            existing.setToken(token);
            pushTokenMapper.updateById(existing);
        } else {
            pushTokenMapper.insert(PushTokenDO.builder()
                    .userId(userId)
                    .userType(userType)
                    .platform(platform)
                    .token(token)
                    .build());
        }
    }

    @Override
    public String getToken(Long userId, Integer userType, String platform) {
        PushTokenDO row = pushTokenMapper.selectByUserIdAndUserTypeAndPlatform(userId, userType, platform);
        return row != null ? row.getToken() : null;
    }

    @Override
    public List<PushTokenDO> getTokensByUser(Long userId, Integer userType) {
        return pushTokenMapper.selectListByUserIdAndUserType(userId, userType);
    }

    @Override
    public List<Long> getDistinctUserIdsByUserType(Integer userType) {
        List<PushTokenDO> list = pushTokenMapper.selectListByUserType(userType);
        return list.stream()
                .map(PushTokenDO::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

}
