package cn.iocoder.yudao.module.erp.controller.admin.stock;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location.ErpWarehouseLocationPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location.ErpWarehouseLocationRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location.ErpWarehouseLocationSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpWarehouseDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpWarehouseLocationDO;
import cn.iocoder.yudao.module.erp.service.stock.ErpWarehouseLocationService;
import cn.iocoder.yudao.module.erp.service.stock.ErpWarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

@Tag(name = "管理后台 - ERP 仓库库位")
@RestController
@RequestMapping("/erp/warehouse-location")
@Validated
public class ErpWarehouseLocationController {

    @Resource
    private ErpWarehouseLocationService warehouseLocationService;
    @Resource
    private ErpWarehouseService warehouseService;

    @PostMapping("/create")
    @Operation(summary = "创建库位")
    @PreAuthorize("@ss.hasPermission('erp:warehouse-location:create')")
    public CommonResult<Long> createWarehouseLocation(@Valid @RequestBody ErpWarehouseLocationSaveReqVO createReqVO) {
        return success(warehouseLocationService.createWarehouseLocation(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新库位")
    @PreAuthorize("@ss.hasPermission('erp:warehouse-location:update')")
    public CommonResult<Boolean> updateWarehouseLocation(@Valid @RequestBody ErpWarehouseLocationSaveReqVO updateReqVO) {
        warehouseLocationService.updateWarehouseLocation(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除库位")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:warehouse-location:delete')")
    public CommonResult<Boolean> deleteWarehouseLocation(@RequestParam("id") Long id) {
        warehouseLocationService.deleteWarehouseLocation(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得库位")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:warehouse-location:query')")
    public CommonResult<ErpWarehouseLocationRespVO> getWarehouseLocation(@RequestParam("id") Long id) {
        ErpWarehouseLocationDO location = warehouseLocationService.getWarehouseLocation(id);
        ErpWarehouseLocationRespVO respVO = BeanUtils.toBean(location, ErpWarehouseLocationRespVO.class);
        if (respVO != null && location.getWarehouseId() != null) {
            ErpWarehouseDO warehouse = warehouseService.getWarehouse(location.getWarehouseId());
            if (warehouse != null) {
                respVO.setWarehouseName(warehouse.getName());
            }
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得库位分页")
    @PreAuthorize("@ss.hasPermission('erp:warehouse-location:query')")
    public CommonResult<PageResult<ErpWarehouseLocationRespVO>> getWarehouseLocationPage(
            @Valid ErpWarehouseLocationPageReqVO pageReqVO) {
        PageResult<ErpWarehouseLocationDO> pageResult = warehouseLocationService.getWarehouseLocationPage(pageReqVO);
        // 拼接仓库名称
        Map<Long, ErpWarehouseDO> warehouseMap = warehouseService.getWarehouseMap(
                convertSet(pageResult.getList(), ErpWarehouseLocationDO::getWarehouseId));
        PageResult<ErpWarehouseLocationRespVO> result = BeanUtils.toBean(pageResult, ErpWarehouseLocationRespVO.class);
        result.getList().forEach(vo -> {
            ErpWarehouseDO warehouse = warehouseMap.get(vo.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getName());
            }
        });
        return success(result);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得仓库下的库位精简列表", description = "只包含被开启的库位，主要用于前端的下拉选项")
    @Parameter(name = "warehouseId", description = "仓库编号", required = true)
    public CommonResult<List<ErpWarehouseLocationRespVO>> getWarehouseLocationSimpleList(
            @RequestParam("warehouseId") Long warehouseId) {
        List<ErpWarehouseLocationDO> list = warehouseLocationService.getWarehouseLocationListByWarehouseId(warehouseId);
        return success(convertList(list, location -> new ErpWarehouseLocationRespVO()
                .setId(location.getId())
                .setLocationCode(location.getLocationCode())
                .setLocationName(location.getLocationName())
                .setTemperature(location.getTemperature())));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出库位 Excel")
    @PreAuthorize("@ss.hasPermission('erp:warehouse-location:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWarehouseLocationExcel(@Valid ErpWarehouseLocationPageReqVO pageReqVO,
                                              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpWarehouseLocationDO> list = warehouseLocationService.getWarehouseLocationPage(pageReqVO).getList();
        ExcelUtils.write(response, "仓库库位.xls", "数据", ErpWarehouseLocationRespVO.class,
                BeanUtils.toBean(list, ErpWarehouseLocationRespVO.class));
    }

}
