package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpPeriodClosingDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpPeriodClosingMapper extends BaseMapperX<ErpPeriodClosingDO> {

    default ErpPeriodClosingDO selectByFiscalPeriodId(Long fiscalPeriodId) {
        return selectOne(new LambdaQueryWrapperX<ErpPeriodClosingDO>()
                .eq(ErpPeriodClosingDO::getFiscalPeriodId, fiscalPeriodId)
                .eq(ErpPeriodClosingDO::getStatus, 20));
    }

}
