package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpTaxTemplateDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpTaxTemplateMapper;
import cn.iocoder.yudao.module.erp.service.finance.ErpTaxTemplateService;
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

@Tag(name = "管理后台 - ERP 税率模板")
@RestController
@RequestMapping("/erp/tax-template")
@Validated
public class ErpTaxTemplateController {

    @Resource
    private ErpTaxTemplateService taxTemplateService;
    @Resource
    private ErpTaxTemplateMapper taxTemplateMapper;

    @PostMapping("/create")
    @Operation(summary = "创建税率模板")
    @PreAuthorize("@ss.hasPermission('erp:tax-template:create')")
    public CommonResult<Long> createTaxTemplate(@Valid @RequestBody ErpTaxTemplateDO createReq) {
        return success(taxTemplateService.createTaxTemplate(createReq));
    }

    @PutMapping("/update")
    @Operation(summary = "更新税率模板")
    @PreAuthorize("@ss.hasPermission('erp:tax-template:update')")
    public CommonResult<Boolean> updateTaxTemplate(@Valid @RequestBody ErpTaxTemplateDO updateReq) {
        taxTemplateService.updateTaxTemplate(updateReq);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除税率模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:tax-template:delete')")
    public CommonResult<Boolean> deleteTaxTemplate(@RequestParam("id") Long id) {
        taxTemplateService.deleteTaxTemplate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得税率模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:tax-template:query')")
    public CommonResult<ErpTaxTemplateDO> getTaxTemplate(@RequestParam("id") Long id) {
        return success(taxTemplateService.getTaxTemplate(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得税率模板分页")
    @PreAuthorize("@ss.hasPermission('erp:tax-template:query')")
    public CommonResult<PageResult<ErpTaxTemplateDO>> getTaxTemplatePage(
            PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(taxTemplateMapper.selectPage(pageParam, name, type, status));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得已启用的税率模板列表")
    public CommonResult<List<ErpTaxTemplateDO>> getTaxTemplateSimpleList() {
        return success(taxTemplateService.getSimpleList());
    }

}
