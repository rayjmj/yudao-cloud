package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceScoreItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrPerformanceScoreItemMapper extends BaseMapperX<HrPerformanceScoreItemDO> {

    default List<HrPerformanceScoreItemDO> selectListByScoreId(Long scoreId) {
        return selectList(HrPerformanceScoreItemDO::getScoreId, scoreId);
    }

    default void deleteByScoreId(Long scoreId) {
        delete(HrPerformanceScoreItemDO::getScoreId, scoreId);
    }

}
