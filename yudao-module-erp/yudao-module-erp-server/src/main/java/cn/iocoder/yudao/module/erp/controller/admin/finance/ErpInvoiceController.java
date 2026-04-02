package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.*;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpInvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 发票")
@RestController
@RequestMapping("/erp/invoice")
@Validated
public class ErpInvoiceController {

    @Resource
    private ErpInvoiceService invoiceService;

    @PostMapping("/create")
    @Operation(summary = "创建发票")
    @PreAuthorize("@ss.hasPermission('erp:invoice:create')")
    public CommonResult<Long> createInvoice(@Valid @RequestBody ErpInvoiceSaveReqVO createReqVO) {
        return success(invoiceService.createInvoice(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新发票")
    @PreAuthorize("@ss.hasPermission('erp:invoice:update')")
    public CommonResult<Boolean> updateInvoice(@Valid @RequestBody ErpInvoiceSaveReqVO updateReqVO) {
        invoiceService.updateInvoice(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除发票")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:invoice:delete')")
    public CommonResult<Boolean> deleteInvoice(@RequestParam("id") Long id) {
        invoiceService.deleteInvoice(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得发票")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp:invoice:query')")
    public CommonResult<ErpInvoiceRespVO> getInvoice(@RequestParam("id") Long id) {
        ErpInvoiceDO invoice = invoiceService.getInvoice(id);
        return success(BeanUtils.toBean(invoice, ErpInvoiceRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得发票分页")
    @PreAuthorize("@ss.hasPermission('erp:invoice:query')")
    public CommonResult<PageResult<ErpInvoiceRespVO>> getInvoicePage(@Valid ErpInvoicePageReqVO pageReqVO) {
        PageResult<ErpInvoiceDO> pageResult = invoiceService.getInvoicePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpInvoiceRespVO.class));
    }

    @PutMapping("/verify")
    @Operation(summary = "认证发票")
    @PreAuthorize("@ss.hasPermission('erp:invoice:verify')")
    public CommonResult<Boolean> verifyInvoice(@RequestParam("id") Long id) {
        invoiceService.verifyInvoice(id);
        return success(true);
    }

    @PutMapping("/void")
    @Operation(summary = "作废发票")
    @PreAuthorize("@ss.hasPermission('erp:invoice:void')")
    public CommonResult<Boolean> voidInvoice(@RequestParam("id") Long id) {
        invoiceService.voidInvoice(id);
        return success(true);
    }
}
