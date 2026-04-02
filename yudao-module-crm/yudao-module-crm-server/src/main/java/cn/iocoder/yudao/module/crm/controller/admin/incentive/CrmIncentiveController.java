package cn.iocoder.yudao.module.crm.controller.admin.incentive;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.*;
import cn.iocoder.yudao.module.crm.service.incentive.IncentiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 佣金激励")
@RestController
@RequestMapping("/crm/incentive")
public class CrmIncentiveController {

    @Resource
    private IncentiveService incentiveService;

    // ===== 销售目标 =====
    @PostMapping("/sales-target/create")
    @Operation(summary = "创建销售目标")
    @PreAuthorize("@ss.hasPermission('crm:incentive:create')")
    public CommonResult<Long> createSalesTarget(@Valid @RequestBody IncentiveSalesTargetDO target) {
        return success(incentiveService.createSalesTarget(target));
    }

    @PutMapping("/sales-target/update")
    @Operation(summary = "更新销售目标")
    @PreAuthorize("@ss.hasPermission('crm:incentive:update')")
    public CommonResult<Boolean> updateSalesTarget(@Valid @RequestBody IncentiveSalesTargetDO target) {
        incentiveService.updateSalesTarget(target);
        return success(true);
    }

    @DeleteMapping("/sales-target/delete")
    @Operation(summary = "删除销售目标")
    @PreAuthorize("@ss.hasPermission('crm:incentive:delete')")
    public CommonResult<Boolean> deleteSalesTarget(@RequestParam("id") Long id) {
        incentiveService.deleteSalesTarget(id);
        return success(true);
    }

    @GetMapping("/sales-target/get")
    @Operation(summary = "获得销售目标")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<IncentiveSalesTargetDO> getSalesTarget(@RequestParam("id") Long id) {
        return success(incentiveService.getSalesTarget(id));
    }

    @GetMapping("/sales-target/page")
    @Operation(summary = "获得销售目标分页")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<PageResult<IncentiveSalesTargetDO>> getSalesTargetPage(PageParam pageParam,
            @RequestParam(value = "dimensionType", required = false) Integer dimensionType,
            @RequestParam(value = "periodType", required = false) Integer periodType,
            @RequestParam(value = "periodValue", required = false) String periodValue) {
        return success(incentiveService.getSalesTargetPage(pageParam, dimensionType, periodType, periodValue));
    }

    // ===== 提成规则 =====
    @PostMapping("/commission-rule/create")
    @Operation(summary = "创建提成规则")
    @PreAuthorize("@ss.hasPermission('crm:incentive:create')")
    public CommonResult<Long> createCommissionRule(@Valid @RequestBody IncentiveCommissionRuleDO rule) {
        return success(incentiveService.createCommissionRule(rule));
    }

    @PutMapping("/commission-rule/update")
    @Operation(summary = "更新提成规则")
    @PreAuthorize("@ss.hasPermission('crm:incentive:update')")
    public CommonResult<Boolean> updateCommissionRule(@Valid @RequestBody IncentiveCommissionRuleDO rule) {
        incentiveService.updateCommissionRule(rule);
        return success(true);
    }

    @DeleteMapping("/commission-rule/delete")
    @Operation(summary = "删除提成规则")
    @PreAuthorize("@ss.hasPermission('crm:incentive:delete')")
    public CommonResult<Boolean> deleteCommissionRule(@RequestParam("id") Long id) {
        incentiveService.deleteCommissionRule(id);
        return success(true);
    }

    @GetMapping("/commission-rule/get")
    @Operation(summary = "获得提成规则")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<IncentiveCommissionRuleDO> getCommissionRule(@RequestParam("id") Long id) {
        return success(incentiveService.getCommissionRule(id));
    }

    @GetMapping("/commission-rule/page")
    @Operation(summary = "获得提成规则分页")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<PageResult<IncentiveCommissionRuleDO>> getCommissionRulePage(PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(incentiveService.getCommissionRulePage(pageParam, name, status));
    }

    // ===== 提成明细 =====
    @PostMapping("/commission-record/create")
    @Operation(summary = "创建提成明细")
    @PreAuthorize("@ss.hasPermission('crm:incentive:create')")
    public CommonResult<Long> createCommissionRecord(@Valid @RequestBody IncentiveCommissionRecordDO record) {
        return success(incentiveService.createCommissionRecord(record));
    }

    @PutMapping("/commission-record/update")
    @Operation(summary = "更新提成明细")
    @PreAuthorize("@ss.hasPermission('crm:incentive:update')")
    public CommonResult<Boolean> updateCommissionRecord(@Valid @RequestBody IncentiveCommissionRecordDO record) {
        incentiveService.updateCommissionRecord(record);
        return success(true);
    }

    @DeleteMapping("/commission-record/delete")
    @Operation(summary = "删除提成明细")
    @PreAuthorize("@ss.hasPermission('crm:incentive:delete')")
    public CommonResult<Boolean> deleteCommissionRecord(@RequestParam("id") Long id) {
        incentiveService.deleteCommissionRecord(id);
        return success(true);
    }

    @GetMapping("/commission-record/get")
    @Operation(summary = "获得提成明细")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<IncentiveCommissionRecordDO> getCommissionRecord(@RequestParam("id") Long id) {
        return success(incentiveService.getCommissionRecord(id));
    }

    @GetMapping("/commission-record/page")
    @Operation(summary = "获得提成明细分页")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<PageResult<IncentiveCommissionRecordDO>> getCommissionRecordPage(PageParam pageParam,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "periodValue", required = false) String periodValue,
            @RequestParam(value = "auditStatus", required = false) Integer auditStatus) {
        return success(incentiveService.getCommissionRecordPage(pageParam, userId, periodValue, auditStatus));
    }

    // ===== 返利政策 =====
    @PostMapping("/rebate-policy/create")
    @Operation(summary = "创建返利政策")
    @PreAuthorize("@ss.hasPermission('crm:incentive:create')")
    public CommonResult<Long> createRebatePolicy(@Valid @RequestBody IncentiveDealerRebatePolicyDO policy) {
        return success(incentiveService.createRebatePolicy(policy));
    }

    @PutMapping("/rebate-policy/update")
    @Operation(summary = "更新返利政策")
    @PreAuthorize("@ss.hasPermission('crm:incentive:update')")
    public CommonResult<Boolean> updateRebatePolicy(@Valid @RequestBody IncentiveDealerRebatePolicyDO policy) {
        incentiveService.updateRebatePolicy(policy);
        return success(true);
    }

    @DeleteMapping("/rebate-policy/delete")
    @Operation(summary = "删除返利政策")
    @PreAuthorize("@ss.hasPermission('crm:incentive:delete')")
    public CommonResult<Boolean> deleteRebatePolicy(@RequestParam("id") Long id) {
        incentiveService.deleteRebatePolicy(id);
        return success(true);
    }

    @GetMapping("/rebate-policy/get")
    @Operation(summary = "获得返利政策")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<IncentiveDealerRebatePolicyDO> getRebatePolicy(@RequestParam("id") Long id) {
        return success(incentiveService.getRebatePolicy(id));
    }

    @GetMapping("/rebate-policy/page")
    @Operation(summary = "获得返利政策分页")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<PageResult<IncentiveDealerRebatePolicyDO>> getRebatePolicyPage(PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "rebateType", required = false) Integer rebateType,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(incentiveService.getRebatePolicyPage(pageParam, name, rebateType, status));
    }

    // ===== 返利核算 =====
    @PostMapping("/rebate-record/create")
    @Operation(summary = "创建返利核算")
    @PreAuthorize("@ss.hasPermission('crm:incentive:create')")
    public CommonResult<Long> createRebateRecord(@Valid @RequestBody IncentiveDealerRebateRecordDO record) {
        return success(incentiveService.createRebateRecord(record));
    }

    @PutMapping("/rebate-record/update")
    @Operation(summary = "更新返利核算")
    @PreAuthorize("@ss.hasPermission('crm:incentive:update')")
    public CommonResult<Boolean> updateRebateRecord(@Valid @RequestBody IncentiveDealerRebateRecordDO record) {
        incentiveService.updateRebateRecord(record);
        return success(true);
    }

    @DeleteMapping("/rebate-record/delete")
    @Operation(summary = "删除返利核算")
    @PreAuthorize("@ss.hasPermission('crm:incentive:delete')")
    public CommonResult<Boolean> deleteRebateRecord(@RequestParam("id") Long id) {
        incentiveService.deleteRebateRecord(id);
        return success(true);
    }

    @GetMapping("/rebate-record/get")
    @Operation(summary = "获得返利核算")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<IncentiveDealerRebateRecordDO> getRebateRecord(@RequestParam("id") Long id) {
        return success(incentiveService.getRebateRecord(id));
    }

    @GetMapping("/rebate-record/page")
    @Operation(summary = "获得返利核算分页")
    @PreAuthorize("@ss.hasPermission('crm:incentive:query')")
    public CommonResult<PageResult<IncentiveDealerRebateRecordDO>> getRebateRecordPage(PageParam pageParam,
            @RequestParam(value = "dealerId", required = false) Long dealerId,
            @RequestParam(value = "periodValue", required = false) String periodValue,
            @RequestParam(value = "auditStatus", required = false) Integer auditStatus) {
        return success(incentiveService.getRebateRecordPage(pageParam, dealerId, periodValue, auditStatus));
    }

}
