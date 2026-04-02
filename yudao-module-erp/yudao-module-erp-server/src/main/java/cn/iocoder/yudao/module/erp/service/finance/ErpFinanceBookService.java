package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceBookDO;

import java.util.List;

/**
 * ERP 账簿 Service 接口
 */
public interface ErpFinanceBookService {

    Long createFinanceBook(ErpFinanceBookDO createReq);

    void updateFinanceBook(ErpFinanceBookDO updateReq);

    void deleteFinanceBook(Long id);

    ErpFinanceBookDO getFinanceBook(Long id);

    List<ErpFinanceBookDO> getSimpleList();

}
