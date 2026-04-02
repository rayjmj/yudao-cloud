package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceScoreDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrPerformanceScoreMapper extends BaseMapperX<HrPerformanceScoreDO> {

    default PageResult<HrPerformanceScoreDO> selectPage(PageParam reqVO, Long userId, String periodValue, Integer status) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HrPerformanceScoreDO>()
                .eqIfPresent(HrPerformanceScoreDO::getUserId, userId)
                .likeIfPresent(HrPerformanceScoreDO::getPeriodValue, periodValue)
                .eqIfPresent(HrPerformanceScoreDO::getStatus, status)
                .orderByDesc(HrPerformanceScoreDO::getId));
    }

}
