package cn.iocoder.yudao.module.aiquotient.dal.mysql.dashboard;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard.AqDashboardWidgetDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 仪表板组件 Mapper
 */
@Mapper
public interface AqDashboardWidgetMapper extends BaseMapperX<AqDashboardWidgetDO> {

    default List<AqDashboardWidgetDO> selectListByDashboardId(Long dashboardId) {
        return selectList(new LambdaQueryWrapperX<AqDashboardWidgetDO>()
                .eq(AqDashboardWidgetDO::getDashboardId, dashboardId)
                .orderByAsc(AqDashboardWidgetDO::getSort));
    }

    default void deleteByDashboardId(Long dashboardId) {
        delete(new LambdaQueryWrapperX<AqDashboardWidgetDO>()
                .eq(AqDashboardWidgetDO::getDashboardId, dashboardId));
    }

}
