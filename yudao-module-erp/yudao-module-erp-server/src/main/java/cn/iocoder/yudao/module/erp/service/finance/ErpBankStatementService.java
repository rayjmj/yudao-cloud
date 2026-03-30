package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankStatementPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankStatementDO;

import java.time.LocalDate;
import java.util.List;

/**
 * ERP 银行流水 Service 接口
 */
public interface ErpBankStatementService {

    /**
     * 从银行拉取流水并入库
     *
     * @param bankAccountId 银行账户编号
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 新增条数
     */
    int fetchAndSaveStatements(Long bankAccountId, LocalDate startDate, LocalDate endDate);

    ErpBankStatementDO getBankStatement(Long id);

    PageResult<ErpBankStatementDO> getBankStatementPage(ErpBankStatementPageReqVO pageReqVO);

    List<ErpBankStatementDO> getBankStatementListByAccountAndDate(Long bankAccountId, LocalDate startDate, LocalDate endDate);

}
