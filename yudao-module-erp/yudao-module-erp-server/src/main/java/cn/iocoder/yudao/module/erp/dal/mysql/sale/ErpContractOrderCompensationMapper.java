package cn.iocoder.yudao.module.erp.dal.mysql.sale;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpContractOrderCompensationDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ErpContractOrderCompensationMapper extends BaseMapperX<ErpContractOrderCompensationDO> {

    default ErpContractOrderCompensationDO selectByContractId(Long contractId) {
        return selectOne(ErpContractOrderCompensationDO::getContractId, contractId);
    }

    default List<ErpContractOrderCompensationDO> selectPendingList() {
        return selectList(new LambdaQueryWrapperX<ErpContractOrderCompensationDO>()
                .eq(ErpContractOrderCompensationDO::getStatus, 0)
                .le(ErpContractOrderCompensationDO::getNextRetryTime, LocalDateTime.now())
                .orderByAsc(ErpContractOrderCompensationDO::getNextRetryTime));
    }

}
