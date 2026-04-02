package cn.iocoder.yudao.module.crm.dal.mysql.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.IncentiveDealerRebatePolicyDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IncentiveDealerRebatePolicyMapper extends BaseMapperX<IncentiveDealerRebatePolicyDO> {

    default PageResult<IncentiveDealerRebatePolicyDO> selectPage(PageParam reqVO, String name, Integer rebateType, Integer status) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IncentiveDealerRebatePolicyDO>()
                .likeIfPresent(IncentiveDealerRebatePolicyDO::getName, name)
                .eqIfPresent(IncentiveDealerRebatePolicyDO::getRebateType, rebateType)
                .eqIfPresent(IncentiveDealerRebatePolicyDO::getStatus, status)
                .orderByDesc(IncentiveDealerRebatePolicyDO::getId));
    }

}
