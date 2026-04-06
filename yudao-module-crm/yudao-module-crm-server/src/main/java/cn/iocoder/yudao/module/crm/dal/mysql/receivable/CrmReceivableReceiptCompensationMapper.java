package cn.iocoder.yudao.module.crm.dal.mysql.receivable;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.receivable.CrmReceivableReceiptCompensationDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CrmReceivableReceiptCompensationMapper extends BaseMapperX<CrmReceivableReceiptCompensationDO> {

    default List<CrmReceivableReceiptCompensationDO> selectPendingList() {
        return selectList(new LambdaQueryWrapperX<CrmReceivableReceiptCompensationDO>()
                .eq(CrmReceivableReceiptCompensationDO::getStatus, 0)
                .le(CrmReceivableReceiptCompensationDO::getNextRetryTime, LocalDateTime.now())
                .orderByAsc(CrmReceivableReceiptCompensationDO::getId));
    }

}
