package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report.*;

import java.time.LocalDate;
import java.util.List;

/**
 * ERP 财务报表 Service 接口
 */
public interface ErpFinanceReportService {

    /**
     * 获得科目余额表
     *
     * @param fiscalYearId 会计年度编号
     * @param endDate 截止日期
     * @return 科目余额列表
     */
    List<ErpAccountBalanceRespVO> getAccountBalanceReport(Long fiscalYearId, LocalDate endDate);

    /**
     * 执行期末结转
     *
     * @param fiscalPeriodId 会计期间编号
     * @return 生成的结转凭证 ID
     */
    Long executePeriodClosing(Long fiscalPeriodId);

    /**
     * 获得试算平衡表
     *
     * @param fiscalYearId 会计年度编号
     * @param startDate 期间开始日期
     * @param endDate 期间结束日期
     * @return 试算平衡表
     */
    List<ErpTrialBalanceRespVO> getTrialBalanceReport(Long fiscalYearId, LocalDate startDate, LocalDate endDate);

    /**
     * 获得利润表
     *
     * @param fiscalYearId 会计年度编号
     * @param startDate 期间开始日期
     * @param endDate 期间结束日期
     * @return 利润表
     */
    ErpProfitLossRespVO getProfitLossReport(Long fiscalYearId, LocalDate startDate, LocalDate endDate);

    /**
     * 获得资产负债表
     *
     * @param fiscalYearId 会计年度编号
     * @param endDate 截止日期
     * @return 资产负债表
     */
    ErpBalanceSheetRespVO getBalanceSheetReport(Long fiscalYearId, LocalDate endDate);

    /**
     * 获得现金流量表
     *
     * @param fiscalYearId 会计年度编号
     * @param startDate 期间开始日期
     * @param endDate 期间结束日期
     * @return 现金流量表
     */
    ErpCashFlowRespVO getCashFlowReport(Long fiscalYearId, LocalDate startDate, LocalDate endDate);

    /**
     * 获得应收账款账龄分析
     *
     * @param endDate 截止日期
     * @return 账龄分析列表
     */
    List<ErpAgingRespVO> getArAgingReport(LocalDate endDate);

    /**
     * 获得应付账款账龄分析
     *
     * @param endDate 截止日期
     * @return 账龄分析列表
     */
    List<ErpAgingRespVO> getApAgingReport(LocalDate endDate);

}
