package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.*;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceApplyDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpInvoiceApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 开票申请")
@RestController
@RequestMapping("/erp/invoice-apply")
@Validated
public class ErpInvoiceApplyController {

    @Resource
    private ErpInvoiceApplyService applyService;

    @PostMapping("/create")
    @Operation(summary = "创建开票申请")
    @PreAuthorize("@ss.hasPermission('erp:invoice-apply:create')")
    public CommonResult<Long> createApply(@Valid @RequestBody ErpInvoiceApplySaveReqVO createReqVO) {
        return success(applyService.createApply(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新开票申请")
    @PreAuthorize("@ss.hasPermission('erp:invoice-apply:update')")
    public CommonResult<Boolean> updateApply(@Valid @RequestBody ErpInvoiceApplySaveReqVO updateReqVO) {
        applyService.updateApply(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除开票申请")
    @PreAuthorize("@ss.hasPermission('erp:invoice-apply:delete')")
    public CommonResult<Boolean> deleteApply(@RequestParam("id") Long id) {
        applyService.deleteApply(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得开票申请")
    @PreAuthorize("@ss.hasPermission('erp:invoice-apply:query')")
    public CommonResult<ErpInvoiceApplyRespVO> getApply(@RequestParam("id") Long id) {
        ErpInvoiceApplyDO apply = applyService.getApply(id);
        return success(BeanUtils.toBean(apply, ErpInvoiceApplyRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得开票申请分页")
    @PreAuthorize("@ss.hasPermission('erp:invoice-apply:query')")
    public CommonResult<PageResult<ErpInvoiceApplyRespVO>> getApplyPage(@Valid ErpInvoiceApplyPageReqVO pageReqVO) {
        PageResult<ErpInvoiceApplyDO> pageResult = applyService.getApplyPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpInvoiceApplyRespVO.class));
    }

    @PutMapping("/audit")
    @Operation(summary = "审核开票申请")
    @PreAuthorize("@ss.hasPermission('erp:invoice-apply:audit')")
    public CommonResult<Boolean> auditApply(@RequestParam("id") Long id, @RequestParam("approved") Boolean approved) {
        applyService.auditApply(id, approved);
        return success(true);
    }
}
