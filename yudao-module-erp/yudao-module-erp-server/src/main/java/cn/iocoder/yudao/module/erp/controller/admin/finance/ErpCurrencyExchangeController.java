package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpCurrencyExchangeRateSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpCurrencyExchangeRateDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpCurrencyExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 汇率管理")
@RestController
@RequestMapping("/erp/currency-exchange")
@Validated
public class ErpCurrencyExchangeController {

    @Resource
    private ErpCurrencyExchangeRateService currencyExchangeRateService;

    @PostMapping("/create")
    @Operation(summary = "创建汇率")
    @PreAuthorize("@ss.hasPermission('erp:currency-exchange:create')")
    public CommonResult<Long> createCurrencyExchange(@Valid @RequestBody ErpCurrencyExchangeRateSaveReqVO createReqVO) {
        return success(currencyExchangeRateService.createExchangeRate(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新汇率")
    @PreAuthorize("@ss.hasPermission('erp:currency-exchange:update')")
    public CommonResult<Boolean> updateCurrencyExchange(@Valid @RequestBody ErpCurrencyExchangeRateSaveReqVO updateReqVO) {
        currencyExchangeRateService.updateExchangeRate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除汇率")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:currency-exchange:delete')")
    public CommonResult<Boolean> deleteCurrencyExchange(@RequestParam("id") Long id) {
        currencyExchangeRateService.deleteExchangeRate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得汇率")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:currency-exchange:query')")
    public CommonResult<ErpCurrencyExchangeRateDO> getCurrencyExchange(@RequestParam("id") Long id) {
        return success(currencyExchangeRateService.getExchangeRate(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得汇率分页")
    @PreAuthorize("@ss.hasPermission('erp:currency-exchange:query')")
    public CommonResult<PageResult<ErpCurrencyExchangeRateDO>> getCurrencyExchangePage(
            PageParam pageParam,
            @RequestParam(value = "fromCurrency", required = false) String fromCurrency,
            @RequestParam(value = "toCurrency", required = false) String toCurrency) {
        return success(currencyExchangeRateService.getExchangeRatePage(pageParam, fromCurrency, toCurrency));
    }

    @GetMapping("/list")
    @Operation(summary = "获得汇率列表")
    @PreAuthorize("@ss.hasPermission('erp:currency-exchange:query')")
    public CommonResult<List<ErpCurrencyExchangeRateDO>> getCurrencyExchangeList(
            @RequestParam(value = "fromCurrency", required = false) String fromCurrency) {
        return success(currencyExchangeRateService.getExchangeRateList(fromCurrency));
    }

}
