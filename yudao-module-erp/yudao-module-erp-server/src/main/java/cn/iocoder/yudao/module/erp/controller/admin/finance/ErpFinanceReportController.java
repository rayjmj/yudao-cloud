package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report.*;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 财务报表")
@RestController
@RequestMapping("/erp/finance-report")
@Validated
public class ErpFinanceReportController {

    @Resource
    private ErpFinanceReportService financeReportService;

    @GetMapping("/account-balance")
    @Operation(summary = "获得科目余额表")
    @PreAuthorize("@ss.hasPermission('erp:finance-report:query')")
    public CommonResult<List<ErpAccountBalanceRespVO>> getAccountBalanceReport(
            @RequestParam("fiscalYearId") Long fiscalYearId,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return success(financeReportService.getAccountBalanceReport(fiscalYearId, endDate));
    }

    @PostMapping("/period-closing")
    @Operation(summary = "执行期末结转")
    @Parameter(name = "fiscalPeriodId", description = "会计期间编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-report:period-closing')")
    public CommonResult<Long> executePeriodClosing(@RequestParam("fiscalPeriodId") Long fiscalPeriodId) {
        return success(financeReportService.executePeriodClosing(fiscalPeriodId));
    }

    @GetMapping("/trial-balance")
    @Operation(summary = "获得试算平衡表")
    @PreAuthorize("@ss.hasPermission('erp:finance-report:query')")
    public CommonResult<List<ErpTrialBalanceRespVO>> getTrialBalanceReport(
            @RequestParam("fiscalYearId") Long fiscalYearId,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return success(financeReportService.getTrialBalanceReport(fiscalYearId, startDate, endDate));
    }

    @GetMapping("/profit-loss")
    @Operation(summary = "获得利润表")
    @PreAuthorize("@ss.hasPermission('erp:finance-report:query')")
    public CommonResult<ErpProfitLossRespVO> getProfitLossReport(
            @RequestParam("fiscalYearId") Long fiscalYearId,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return success(financeReportService.getProfitLossReport(fiscalYearId, startDate, endDate));
    }

    @GetMapping("/balance-sheet")
    @Operation(summary = "获得资产负债表")
    @PreAuthorize("@ss.hasPermission('erp:finance-report:query')")
    public CommonResult<ErpBalanceSheetRespVO> getBalanceSheetReport(
            @RequestParam("fiscalYearId") Long fiscalYearId,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return success(financeReportService.getBalanceSheetReport(fiscalYearId, endDate));
    }

    @GetMapping("/cash-flow")
    @Operation(summary = "获得现金流量表")
    @PreAuthorize("@ss.hasPermission('erp:finance-report:query')")
    public CommonResult<ErpCashFlowRespVO> getCashFlowReport(
            @RequestParam("fiscalYearId") Long fiscalYearId,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return success(financeReportService.getCashFlowReport(fiscalYearId, startDate, endDate));
    }

    @GetMapping("/ar-aging")
    @Operation(summary = "获得应收账款账龄分析")
    @PreAuthorize("@ss.hasPermission('erp:finance-report:query')")
    public CommonResult<List<ErpAgingRespVO>> getArAgingReport(
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return success(financeReportService.getArAgingReport(endDate));
    }

    @GetMapping("/ap-aging")
    @Operation(summary = "获得应付账款账龄分析")
    @PreAuthorize("@ss.hasPermission('erp:finance-report:query')")
    public CommonResult<List<ErpAgingRespVO>> getApAgingReport(
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return success(financeReportService.getApAgingReport(endDate));
    }

}
