package cn.iocoder.yudao.module.crm.dal.mysql.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.IncentiveSalesTargetDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IncentiveSalesTargetMapper extends BaseMapperX<IncentiveSalesTargetDO> {

    default PageResult<IncentiveSalesTargetDO> selectPage(PageParam reqVO, Integer dimensionType, Integer periodType, String periodValue) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IncentiveSalesTargetDO>()
                .eqIfPresent(IncentiveSalesTargetDO::getDimensionType, dimensionType)
                .eqIfPresent(IncentiveSalesTargetDO::getPeriodType, periodType)
                .likeIfPresent(IncentiveSalesTargetDO::getPeriodValue, periodValue)
                .orderByDesc(IncentiveSalesTargetDO::getId));
    }

}
