package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry.ErpGlEntryPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpGlEntryDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ErpGlEntryMapper extends BaseMapperX<ErpGlEntryDO> {

    default PageResult<ErpGlEntryDO> selectPage(ErpGlEntryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpGlEntryDO>()
                .eqIfPresent(ErpGlEntryDO::getAccountId, reqVO.getAccountId())
                .eqIfPresent(ErpGlEntryDO::getVoucherType, reqVO.getVoucherType())
                .eqIfPresent(ErpGlEntryDO::getFiscalYearId, reqVO.getFiscalYearId())
                .eqIfPresent(ErpGlEntryDO::getFiscalPeriodId, reqVO.getFiscalPeriodId())
                .geIfPresent(ErpGlEntryDO::getPostingDate, reqVO.getPostingDateStart())
                .leIfPresent(ErpGlEntryDO::getPostingDate, reqVO.getPostingDateEnd())
                .orderByDesc(ErpGlEntryDO::getPostingDate)
                .orderByDesc(ErpGlEntryDO::getId));
    }

    default List<ErpGlEntryDO> selectListByVoucher(String voucherType, Long voucherId) {
        return selectList(new LambdaQueryWrapperX<ErpGlEntryDO>()
                .eq(ErpGlEntryDO::getVoucherType, voucherType)
                .eq(ErpGlEntryDO::getVoucherId, voucherId)
                .orderByAsc(ErpGlEntryDO::getId));
    }

    default List<ErpGlEntryDO> selectListByAccountAndPeriod(Long accountId, Long fiscalPeriodId) {
        return selectList(new LambdaQueryWrapperX<ErpGlEntryDO>()
                .eq(ErpGlEntryDO::getAccountId, accountId)
                .eqIfPresent(ErpGlEntryDO::getFiscalPeriodId, fiscalPeriodId)
                .orderByAsc(ErpGlEntryDO::getPostingDate));
    }

    default List<ErpGlEntryDO> selectListByFiscalYear(Long fiscalYearId) {
        return selectList(new LambdaQueryWrapperX<ErpGlEntryDO>()
                .eq(ErpGlEntryDO::getFiscalYearId, fiscalYearId)
                .orderByAsc(ErpGlEntryDO::getPostingDate));
    }

    default List<ErpGlEntryDO> selectListByDateRange(LocalDate startDate, LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<ErpGlEntryDO>()
                .ge(ErpGlEntryDO::getPostingDate, startDate)
                .le(ErpGlEntryDO::getPostingDate, endDate)
                .orderByAsc(ErpGlEntryDO::getPostingDate));
    }

    default long selectCountByAccountId(Long accountId) {
        return selectCount(ErpGlEntryDO::getAccountId, accountId);
    }

}
