package cn.iocoder.yudao.module.crm.dal.mysql.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.IncentiveCommissionRuleDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IncentiveCommissionRuleMapper extends BaseMapperX<IncentiveCommissionRuleDO> {

    default PageResult<IncentiveCommissionRuleDO> selectPage(PageParam reqVO, String name, Integer status) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IncentiveCommissionRuleDO>()
                .likeIfPresent(IncentiveCommissionRuleDO::getName, name)
                .eqIfPresent(IncentiveCommissionRuleDO::getStatus, status)
                .orderByDesc(IncentiveCommissionRuleDO::getId));
    }

}
