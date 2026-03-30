package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetItemDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpBudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 预算")
@RestController
@RequestMapping("/erp/budget")
@Validated
public class ErpBudgetController {

    @Resource
    private ErpBudgetService budgetService;

    @PostMapping("/create")
    @Operation(summary = "创建预算")
    @PreAuthorize("@ss.hasPermission('erp:budget:create')")
    public CommonResult<Long> createBudget(@Valid @RequestBody BudgetSaveReqVO reqVO) {
        return success(budgetService.createBudget(reqVO.getBudget(), reqVO.getItems()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新预算")
    @PreAuthorize("@ss.hasPermission('erp:budget:update')")
    public CommonResult<Boolean> updateBudget(@Valid @RequestBody BudgetSaveReqVO reqVO) {
        budgetService.updateBudget(reqVO.getBudget(), reqVO.getItems());
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除预算")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:budget:delete')")
    public CommonResult<Boolean> deleteBudget(@RequestParam("id") Long id) {
        budgetService.deleteBudget(id);
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获得预算分页")
    @PreAuthorize("@ss.hasPermission('erp:budget:query')")
    public CommonResult<PageResult<ErpBudgetDO>> getBudgetPage(
            PageParam pageParam,
            @RequestParam(value = "fiscalYearId", required = false) Long fiscalYearId,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(budgetService.getBudgetPage(pageParam, fiscalYearId, status));
    }

    @GetMapping("/get")
    @Operation(summary = "获得预算")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:budget:query')")
    public CommonResult<BudgetRespVO> getBudget(@RequestParam("id") Long id) {
        ErpBudgetDO budget = budgetService.getBudget(id);
        if (budget == null) {
            return success(null);
        }
        BudgetRespVO respVO = new BudgetRespVO();
        respVO.setBudget(budget);
        respVO.setItems(budgetService.getBudgetItemList(id));
        return success(respVO);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新预算状态")
    @PreAuthorize("@ss.hasPermission('erp:budget:update-status')")
    public CommonResult<Boolean> updateBudgetStatus(@RequestParam("id") Long id,
                                                    @RequestParam("status") Integer status) {
        budgetService.updateBudgetStatus(id, status);
        return success(true);
    }

    @Data
    public static class BudgetSaveReqVO {
        private ErpBudgetDO budget;
        private List<ErpBudgetItemDO> items;
    }

    @Data
    public static class BudgetRespVO {
        private ErpBudgetDO budget;
        private List<ErpBudgetItemDO> items;
    }

}
