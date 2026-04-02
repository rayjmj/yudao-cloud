package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceSchemeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrPerformanceSchemeMapper extends BaseMapperX<HrPerformanceSchemeDO> {

    default PageResult<HrPerformanceSchemeDO> selectPage(PageParam reqVO, String name, Integer periodType, Integer status) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HrPerformanceSchemeDO>()
                .likeIfPresent(HrPerformanceSchemeDO::getName, name)
                .eqIfPresent(HrPerformanceSchemeDO::getPeriodType, periodType)
                .eqIfPresent(HrPerformanceSchemeDO::getStatus, status)
                .orderByDesc(HrPerformanceSchemeDO::getId));
    }

}
