package cn.iocoder.yudao.module.erp.service.stock;

import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockTransferSuggestionDO;

import java.util.List;

public interface ErpStockTransferSuggestionService {

    /**
     * 自动扫描库存不均衡并生成调拨建议
     */
    void generateTransferSuggestions();

    /**
     * 获取待处理的调拨建议
     */
    List<ErpStockTransferSuggestionDO> getPendingSuggestions();

    /**
     * 采纳调拨建议（创建调拨单）
     */
    void acceptSuggestion(Long id);

    /**
     * 忽略调拨建议
     */
    void ignoreSuggestion(Long id);

}
