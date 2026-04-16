package cn.iocoder.yudao.module.aiquotient.dal.mysql.dashboard;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo.AqDashboardPageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard.AqDashboardDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 智能问数 仪表板 Mapper
 */
@Mapper
public interface AqDashboardMapper extends BaseMapperX<AqDashboardDO> {

    default PageResult<AqDashboardDO> selectPage(AqDashboardPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqDashboardDO>()
                .likeIfPresent(AqDashboardDO::getName, reqVO.getName())
                .eqIfPresent(AqDashboardDO::getStatus, reqVO.getStatus())
                .orderByDesc(AqDashboardDO::getId));
    }

}
