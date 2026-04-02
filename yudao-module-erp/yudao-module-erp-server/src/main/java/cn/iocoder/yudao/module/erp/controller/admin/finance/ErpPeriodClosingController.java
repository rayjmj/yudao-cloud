package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpPeriodClosingDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceReportService;
import cn.iocoder.yudao.module.erp.service.finance.ErpPeriodClosingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 期末结转")
@RestController
@RequestMapping("/erp/period-closing")
@Validated
public class ErpPeriodClosingController {

    @Resource
    private ErpPeriodClosingService periodClosingService;
    @Resource
    private ErpFinanceReportService financeReportService;

    @PostMapping("/execute")
    @Operation(summary = "执行期末结转")
    @Parameter(name = "fiscalPeriodId", description = "会计期间编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:period-closing:create')")
    public CommonResult<Long> executePeriodClosing(@RequestParam("fiscalPeriodId") Long fiscalPeriodId) {
        return success(financeReportService.executePeriodClosing(fiscalPeriodId));
    }

    @GetMapping("/get")
    @Operation(summary = "获得期末结转记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:period-closing:query')")
    public CommonResult<ErpPeriodClosingDO> getPeriodClosing(@RequestParam("id") Long id) {
        return success(periodClosingService.getPeriodClosing(id));
    }

    @GetMapping("/get-by-period")
    @Operation(summary = "根据会计期间获得结转记录")
    @Parameter(name = "fiscalPeriodId", description = "会计期间编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:period-closing:query')")
    public CommonResult<ErpPeriodClosingDO> getPeriodClosingByFiscalPeriodId(
            @RequestParam("fiscalPeriodId") Long fiscalPeriodId) {
        return success(periodClosingService.getPeriodClosingByFiscalPeriodId(fiscalPeriodId));
    }

    @GetMapping("/page")
    @Operation(summary = "获得期末结转记录分页")
    @PreAuthorize("@ss.hasPermission('erp:period-closing:query')")
    public CommonResult<PageResult<ErpPeriodClosingDO>> getPeriodClosingPage(
            PageParam pageParam,
            @RequestParam(value = "fiscalYearId", required = false) Long fiscalYearId,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(periodClosingService.getPeriodClosingPage(pageParam, fiscalYearId, status));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除期末结转记录（反结转）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:period-closing:delete')")
    public CommonResult<Boolean> deletePeriodClosing(@RequestParam("id") Long id) {
        periodClosingService.deletePeriodClosing(id);
        return success(true);
    }

}
