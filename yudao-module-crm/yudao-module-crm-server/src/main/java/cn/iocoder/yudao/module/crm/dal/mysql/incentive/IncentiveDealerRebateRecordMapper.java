package cn.iocoder.yudao.module.crm.dal.mysql.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.IncentiveDealerRebateRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IncentiveDealerRebateRecordMapper extends BaseMapperX<IncentiveDealerRebateRecordDO> {

    default PageResult<IncentiveDealerRebateRecordDO> selectPage(PageParam reqVO, Long dealerId, String periodValue, Integer auditStatus) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IncentiveDealerRebateRecordDO>()
                .eqIfPresent(IncentiveDealerRebateRecordDO::getDealerId, dealerId)
                .likeIfPresent(IncentiveDealerRebateRecordDO::getPeriodValue, periodValue)
                .eqIfPresent(IncentiveDealerRebateRecordDO::getAuditStatus, auditStatus)
                .orderByDesc(IncentiveDealerRebateRecordDO::getId));
    }

}
