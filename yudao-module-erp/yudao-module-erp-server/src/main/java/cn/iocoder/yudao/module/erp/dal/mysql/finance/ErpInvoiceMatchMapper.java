package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceMatchDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpInvoiceMatchMapper extends BaseMapperX<ErpInvoiceMatchDO> {

    default List<ErpInvoiceMatchDO> selectListByInvoiceId(Long invoiceId) {
        return selectList(new LambdaQueryWrapperX<ErpInvoiceMatchDO>()
                .eq(ErpInvoiceMatchDO::getInvoiceId, invoiceId));
    }

    default List<ErpInvoiceMatchDO> selectListByBizId(Long bizId, Integer bizType) {
        return selectList(new LambdaQueryWrapperX<ErpInvoiceMatchDO>()
                .eq(ErpInvoiceMatchDO::getBizId, bizId)
                .eq(ErpInvoiceMatchDO::getBizType, bizType));
    }
}
