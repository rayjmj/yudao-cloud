package cn.iocoder.yudao.module.databi.service.favorite;

import cn.iocoder.yudao.module.databi.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.databi.dal.mysql.favorite.FavoriteMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 收藏 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;

    @Override
    public void add(Long userId, Integer resourceType, Long resourceId) {
        // 校验是否已收藏
        if (isFavorited(userId, resourceType, resourceId)) {
            throw exception(FAVORITE_ALREADY_EXISTS);
        }
        // 插入
        FavoriteDO favorite = FavoriteDO.builder()
                .userId(userId)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .build();
        favoriteMapper.insert(favorite);
    }

    @Override
    public void remove(Long userId, Integer resourceType, Long resourceId) {
        FavoriteDO favorite = selectByUniqueKey(userId, resourceType, resourceId);
        if (favorite == null) {
            throw exception(FAVORITE_NOT_EXISTS);
        }
        favoriteMapper.deleteById(favorite.getId());
    }

    @Override
    public List<FavoriteDO> getList(Long userId) {
        return favoriteMapper.selectList(new LambdaQueryWrapper<FavoriteDO>()
                .eq(FavoriteDO::getUserId, userId)
                .orderByDesc(FavoriteDO::getId));
    }

    @Override
    public boolean isFavorited(Long userId, Integer resourceType, Long resourceId) {
        return selectByUniqueKey(userId, resourceType, resourceId) != null;
    }

    // ========== 内部方法 ==========

    private FavoriteDO selectByUniqueKey(Long userId, Integer resourceType, Long resourceId) {
        return favoriteMapper.selectOne(new LambdaQueryWrapper<FavoriteDO>()
                .eq(FavoriteDO::getUserId, userId)
                .eq(FavoriteDO::getResourceType, resourceType)
                .eq(FavoriteDO::getResourceId, resourceId));
    }

}
