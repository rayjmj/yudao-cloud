package cn.iocoder.yudao.module.crm.dal.mysql.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.IncentiveCommissionRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IncentiveCommissionRecordMapper extends BaseMapperX<IncentiveCommissionRecordDO> {

    default PageResult<IncentiveCommissionRecordDO> selectPage(PageParam reqVO, Long userId, String periodValue, Integer auditStatus) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IncentiveCommissionRecordDO>()
                .eqIfPresent(IncentiveCommissionRecordDO::getUserId, userId)
                .likeIfPresent(IncentiveCommissionRecordDO::getPeriodValue, periodValue)
                .eqIfPresent(IncentiveCommissionRecordDO::getAuditStatus, auditStatus)
                .orderByDesc(IncentiveCommissionRecordDO::getId));
    }

    /**
     * 查询指定用户、指定期间、已审核(auditStatus=1)的提成记录
     */
    default List<IncentiveCommissionRecordDO> selectApprovedByUserAndPeriod(Long userId, String periodValue) {
        return selectList(new LambdaQueryWrapperX<IncentiveCommissionRecordDO>()
                .eq(IncentiveCommissionRecordDO::getUserId, userId)
                .eq(IncentiveCommissionRecordDO::getPeriodValue, periodValue)
                .eq(IncentiveCommissionRecordDO::getAuditStatus, 1));
    }

}
