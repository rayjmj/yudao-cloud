package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankStatementPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankStatementDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ErpBankStatementMapper extends BaseMapperX<ErpBankStatementDO> {

    default PageResult<ErpBankStatementDO> selectPage(ErpBankStatementPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpBankStatementDO>()
                .eqIfPresent(ErpBankStatementDO::getBankAccountId, reqVO.getBankAccountId())
                .eqIfPresent(ErpBankStatementDO::getDirection, reqVO.getDirection())
                .eqIfPresent(ErpBankStatementDO::getReconcileStatus, reqVO.getReconcileStatus())
                .betweenIfPresent(ErpBankStatementDO::getTransactionDate, reqVO.getTransactionDateStart(), reqVO.getTransactionDateEnd())
                .orderByDesc(ErpBankStatementDO::getTransactionTime));
    }

    default ErpBankStatementDO selectByBankSerialNo(String bankSerialNo) {
        return selectOne(new LambdaQueryWrapperX<ErpBankStatementDO>()
                .eq(ErpBankStatementDO::getBankSerialNo, bankSerialNo));
    }

    default List<ErpBankStatementDO> selectListByBankAccountIdAndDateRange(Long bankAccountId,
                                                                           LocalDate startDate, LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<ErpBankStatementDO>()
                .eq(ErpBankStatementDO::getBankAccountId, bankAccountId)
                .between(ErpBankStatementDO::getTransactionDate, startDate, endDate)
                .orderByAsc(ErpBankStatementDO::getTransactionTime));
    }

    default List<ErpBankStatementDO> selectListByReconcileStatus(Integer reconcileStatus) {
        return selectList(new LambdaQueryWrapperX<ErpBankStatementDO>()
                .eq(ErpBankStatementDO::getReconcileStatus, reconcileStatus)
                .orderByAsc(ErpBankStatementDO::getTransactionTime));
    }

}
