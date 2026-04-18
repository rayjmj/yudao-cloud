package cn.iocoder.yudao.module.databi.dal.mysql.favorite;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.favorite.FavoriteDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapperX<FavoriteDO> {
}
