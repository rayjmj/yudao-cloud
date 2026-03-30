package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankTransferItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpBankTransferItemMapper extends BaseMapperX<ErpBankTransferItemDO> {

    default List<ErpBankTransferItemDO> selectListByTransferId(Long transferId) {
        return selectList(new LambdaQueryWrapperX<ErpBankTransferItemDO>()
                .eq(ErpBankTransferItemDO::getTransferId, transferId)
                .orderByAsc(ErpBankTransferItemDO::getSort));
    }

    default void deleteByTransferId(Long transferId) {
        delete(new LambdaQueryWrapperX<ErpBankTransferItemDO>()
                .eq(ErpBankTransferItemDO::getTransferId, transferId));
    }

}
