package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpCostCenterDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpCostCenterService;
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

@Tag(name = "管理后台 - ERP 成本中心")
@RestController
@RequestMapping("/erp/cost-center")
@Validated
public class ErpCostCenterController {

    @Resource
    private ErpCostCenterService costCenterService;

    @PostMapping("/create")
    @Operation(summary = "创建成本中心")
    @PreAuthorize("@ss.hasPermission('erp:cost-center:create')")
    public CommonResult<Long> createCostCenter(@Valid @RequestBody ErpCostCenterDO costCenter) {
        return success(costCenterService.createCostCenter(costCenter));
    }

    @PutMapping("/update")
    @Operation(summary = "更新成本中心")
    @PreAuthorize("@ss.hasPermission('erp:cost-center:update')")
    public CommonResult<Boolean> updateCostCenter(@Valid @RequestBody ErpCostCenterDO costCenter) {
        costCenterService.updateCostCenter(costCenter);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除成本中心")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:cost-center:delete')")
    public CommonResult<Boolean> deleteCostCenter(@RequestParam("id") Long id) {
        costCenterService.deleteCostCenter(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得成本中心")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:cost-center:query')")
    public CommonResult<ErpCostCenterDO> getCostCenter(@RequestParam("id") Long id) {
        return success(costCenterService.getCostCenter(id));
    }

    @GetMapping("/list")
    @Operation(summary = "获得成本中心列表")
    @PreAuthorize("@ss.hasPermission('erp:cost-center:query')")
    public CommonResult<List<ErpCostCenterDO>> getCostCenterList(@RequestParam(value = "status", required = false) Integer status) {
        return success(costCenterService.getCostCenterList(status));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得成本中心精简列表")
    public CommonResult<List<ErpCostCenterDO>> getCostCenterSimpleList() {
        return success(costCenterService.getCostCenterSimpleList());
    }

}
