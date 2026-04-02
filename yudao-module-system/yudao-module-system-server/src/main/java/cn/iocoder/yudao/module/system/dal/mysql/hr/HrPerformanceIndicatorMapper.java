package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceIndicatorDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrPerformanceIndicatorMapper extends BaseMapperX<HrPerformanceIndicatorDO> {

    default List<HrPerformanceIndicatorDO> selectListBySchemeId(Long schemeId) {
        return selectList(HrPerformanceIndicatorDO::getSchemeId, schemeId);
    }

    default void deleteBySchemeId(Long schemeId) {
        delete(HrPerformanceIndicatorDO::getSchemeId, schemeId);
    }

}
