package cn.iocoder.yudao.module.crm.dal.mysql.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.IncentiveCommissionRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IncentiveCommissionRecordMapper extends BaseMapperX<IncentiveCommissionRecordDO> {

    default PageResult<IncentiveCommissionRecordDO> selectPage(PageParam reqVO, Long userId, String periodValue, Integer auditStatus) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IncentiveCommissionRecordDO>()
                .eqIfPresent(IncentiveCommissionRecordDO::getUserId, userId)
                .likeIfPresent(IncentiveCommissionRecordDO::getPeriodValue, periodValue)
                .eqIfPresent(IncentiveCommissionRecordDO::getAuditStatus, auditStatus)
                .orderByDesc(IncentiveCommissionRecordDO::getId));
    }

}
