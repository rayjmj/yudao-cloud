package cn.iocoder.yudao.module.databi.service.favorite;

import cn.iocoder.yudao.module.databi.dal.dataobject.favorite.FavoriteDO;

import java.util.List;

/**
 * DataBI 收藏 Service 接口
 *
 * @author DataBI
 */
public interface FavoriteService {

    /**
     * 添加收藏
     *
     * @param userId       用户编号
     * @param resourceType 资源类型
     * @param resourceId   资源编号
     */
    void add(Long userId, Integer resourceType, Long resourceId);

    /**
     * 取消收藏
     *
     * @param userId       用户编号
     * @param resourceType 资源类型
     * @param resourceId   资源编号
     */
    void remove(Long userId, Integer resourceType, Long resourceId);

    /**
     * 获得用户收藏列表
     *
     * @param userId 用户编号
     * @return 收藏列表
     */
    List<FavoriteDO> getList(Long userId);

    /**
     * 判断是否已收藏
     *
     * @param userId       用户编号
     * @param resourceType 资源类型
     * @param resourceId   资源编号
     * @return 是否已收藏
     */
    boolean isFavorited(Long userId, Integer resourceType, Long resourceId);

}
