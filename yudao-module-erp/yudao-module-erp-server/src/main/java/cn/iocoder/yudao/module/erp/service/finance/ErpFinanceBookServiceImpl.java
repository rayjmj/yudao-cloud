package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceBookDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinanceBookMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.FINANCE_BOOK_NOT_EXISTS;

/**
 * ERP 账簿 Service 实现
 */
@Service
@Validated
public class ErpFinanceBookServiceImpl implements ErpFinanceBookService {

    @Resource
    private ErpFinanceBookMapper financeBookMapper;

    @Override
    public Long createFinanceBook(ErpFinanceBookDO createReq) {
        financeBookMapper.insert(createReq);
        return createReq.getId();
    }

    @Override
    public void updateFinanceBook(ErpFinanceBookDO updateReq) {
        validateExists(updateReq.getId());
        financeBookMapper.updateById(updateReq);
    }

    @Override
    public void deleteFinanceBook(Long id) {
        validateExists(id);
        financeBookMapper.deleteById(id);
    }

    @Override
    public ErpFinanceBookDO getFinanceBook(Long id) {
        return financeBookMapper.selectById(id);
    }

    @Override
    public List<ErpFinanceBookDO> getSimpleList() {
        return financeBookMapper.selectSimpleList();
    }

    private void validateExists(Long id) {
        if (id == null || financeBookMapper.selectById(id) == null) {
            throw exception(FINANCE_BOOK_NOT_EXISTS);
        }
    }

}
