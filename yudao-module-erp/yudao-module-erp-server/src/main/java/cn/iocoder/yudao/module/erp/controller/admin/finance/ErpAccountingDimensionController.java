package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountingDimensionDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountingDimensionValueDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpAccountingDimensionMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpAccountingDimensionValueMapper;
import cn.iocoder.yudao.module.erp.service.finance.ErpAccountingDimensionService;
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

@Tag(name = "管理后台 - ERP 会计维度")
@RestController
@RequestMapping("/erp/accounting-dimension")
@Validated
public class ErpAccountingDimensionController {

    @Resource
    private ErpAccountingDimensionService dimensionService;
    @Resource
    private ErpAccountingDimensionMapper dimensionMapper;
    @Resource
    private ErpAccountingDimensionValueMapper dimensionValueMapper;

    // ========== 维度 CRUD ==========

    @PostMapping("/create")
    @Operation(summary = "创建会计维度")
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:create')")
    public CommonResult<Long> createDimension(@Valid @RequestBody ErpAccountingDimensionDO createReq) {
        return success(dimensionService.createDimension(createReq));
    }

    @PutMapping("/update")
    @Operation(summary = "更新会计维度")
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:update')")
    public CommonResult<Boolean> updateDimension(@Valid @RequestBody ErpAccountingDimensionDO updateReq) {
        dimensionService.updateDimension(updateReq);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除会计维度")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:delete')")
    public CommonResult<Boolean> deleteDimension(@RequestParam("id") Long id) {
        dimensionService.deleteDimension(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得会计维度")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:query')")
    public CommonResult<ErpAccountingDimensionDO> getDimension(@RequestParam("id") Long id) {
        return success(dimensionService.getDimension(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得会计维度分页")
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:query')")
    public CommonResult<PageResult<ErpAccountingDimensionDO>> getDimensionPage(
            PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(dimensionMapper.selectPage(pageParam, name, status));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得已启用的会计维度列表")
    public CommonResult<List<ErpAccountingDimensionDO>> getDimensionSimpleList() {
        return success(dimensionService.getSimpleList());
    }

    // ========== 维度值 CRUD ==========

    @PostMapping("/value/create")
    @Operation(summary = "创建维度值")
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:create')")
    public CommonResult<Long> createDimensionValue(@Valid @RequestBody ErpAccountingDimensionValueDO createReq) {
        return success(dimensionService.createDimensionValue(createReq));
    }

    @PutMapping("/value/update")
    @Operation(summary = "更新维度值")
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:update')")
    public CommonResult<Boolean> updateDimensionValue(@Valid @RequestBody ErpAccountingDimensionValueDO updateReq) {
        dimensionService.updateDimensionValue(updateReq);
        return success(true);
    }

    @DeleteMapping("/value/delete")
    @Operation(summary = "删除维度值")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:delete')")
    public CommonResult<Boolean> deleteDimensionValue(@RequestParam("id") Long id) {
        dimensionService.deleteDimensionValue(id);
        return success(true);
    }

    @GetMapping("/value/page")
    @Operation(summary = "获得维度值分页")
    @PreAuthorize("@ss.hasPermission('erp:accounting-dimension:query')")
    public CommonResult<PageResult<ErpAccountingDimensionValueDO>> getDimensionValuePage(
            PageParam pageParam,
            @RequestParam(value = "dimensionId", required = false) Long dimensionId,
            @RequestParam(value = "value", required = false) String value,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(dimensionValueMapper.selectPage(pageParam, dimensionId, value, status));
    }

    @GetMapping("/value/list")
    @Operation(summary = "获得维度下的已启用值列表")
    @Parameter(name = "dimensionId", description = "维度编号", required = true)
    public CommonResult<List<ErpAccountingDimensionValueDO>> getDimensionValueList(
            @RequestParam("dimensionId") Long dimensionId) {
        return success(dimensionService.getDimensionValueList(dimensionId));
    }

}
