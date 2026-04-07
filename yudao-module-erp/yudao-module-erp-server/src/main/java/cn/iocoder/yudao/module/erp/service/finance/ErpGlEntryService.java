package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry.ErpGlEntryPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry.ErpGlEntryRespVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpGlEntryDO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * ERP 总账分录 Service 接口
 *
 * 总账分录不可变：只有 create 和 query，没有 update 和 delete。
 * 纠错通过红冲（创建反向分录）实现。
 */
public interface ErpGlEntryService {

    /**
     * 批量创建总账分录
     *
     * 校验借方合计 == 贷方合计，不通过则抛异常
     *
     * @param entries 分录列表
     */
    void createEntries(List<ErpGlEntryDO> entries);

    /**
     * 红冲指定凭证的所有分录
     *
     * @param voucherType 凭证类型
     * @param voucherId 凭证 ID
     */
    void reverseEntries(String voucherType, Long voucherId);

    /**
     * 根据凭证来源查询分录
     *
     * @param voucherType 凭证类型
     * @param voucherId 凭证 ID
     * @return 分录列表
     */
    List<ErpGlEntryDO> getEntriesByVoucher(String voucherType, Long voucherId);

    /**
     * 根据会计科目和期间查询分录
     *
     * @param accountId 科目编号
     * @param fiscalPeriodId 期间编号（可为 null 表示不限期间）
     * @return 分录列表
     */
    List<ErpGlEntryDO> getEntriesByAccountAndPeriod(Long accountId, Long fiscalPeriodId);

    /**
     * 查询科目在指定期间的余额（借方合计 - 贷方合计）
     *
     * @param accountId 科目编号
     * @param fiscalPeriodId 期间编号
     * @return 余额（正数为借方余额，负数为贷方余额）
     */
    BigDecimal getAccountBalance(Long accountId, Long fiscalPeriodId);

    /**
     * 查询科目在指定日期范围内的余额
     *
     * @param accountId 科目编号
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 余额
     */
    BigDecimal getAccountBalanceByDateRange(Long accountId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据会计年度查询所有分录
     *
     * @param fiscalYearId 会计年度编号
     * @return 分录列表
     */
    List<ErpGlEntryDO> getEntriesByFiscalYear(Long fiscalYearId);

    /**
     * 检查科目下是否有分录
     *
     * @param accountId 科目编号
     * @return 是否有分录
     */
    boolean hasEntriesByAccountId(Long accountId);

    /**
     * 分页查询总账分录（含科目编码、名称）
     */
    PageResult<ErpGlEntryRespVO> getGlEntryPage(ErpGlEntryPageReqVO pageReqVO);

}
