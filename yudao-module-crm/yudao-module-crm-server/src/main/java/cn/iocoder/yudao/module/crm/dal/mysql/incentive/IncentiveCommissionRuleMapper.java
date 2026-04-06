package cn.iocoder.yudao.module.crm.dal.mysql.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.IncentiveCommissionRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface IncentiveCommissionRuleMapper extends BaseMapperX<IncentiveCommissionRuleDO> {

    default PageResult<IncentiveCommissionRuleDO> selectPage(PageParam reqVO, String name, Integer status) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IncentiveCommissionRuleDO>()
                .likeIfPresent(IncentiveCommissionRuleDO::getName, name)
                .eqIfPresent(IncentiveCommissionRuleDO::getStatus, status)
                .orderByDesc(IncentiveCommissionRuleDO::getId));
    }

    /**
     * 查询指定基准类型下当前生效的提成规则
     */
    default List<IncentiveCommissionRuleDO> selectActiveByBaseType(Integer baseType, LocalDate date) {
        return selectList(new LambdaQueryWrapperX<IncentiveCommissionRuleDO>()
                .eq(IncentiveCommissionRuleDO::getBaseType, baseType)
                .eq(IncentiveCommissionRuleDO::getStatus, 0) // 0=启用
                .le(IncentiveCommissionRuleDO::getEffectiveDate, date)
                .ge(IncentiveCommissionRuleDO::getExpiryDate, date));
    }

}
