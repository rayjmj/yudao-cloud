package cn.iocoder.yudao.module.erp.dal.mysql.stock;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockTransferSuggestionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpStockTransferSuggestionMapper extends BaseMapperX<ErpStockTransferSuggestionDO> {

    default List<ErpStockTransferSuggestionDO> selectPendingList() {
        return selectList(new LambdaQueryWrapperX<ErpStockTransferSuggestionDO>()
                .eq(ErpStockTransferSuggestionDO::getStatus, 0)
                .orderByDesc(ErpStockTransferSuggestionDO::getCreateTime));
    }

}
