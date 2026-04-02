package cn.iocoder.yudao.module.erp.controller.admin.production;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking.ErpMaterialPickingPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking.ErpMaterialPickingRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking.ErpMaterialPickingSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erp.service.production.ErpMaterialPickingService;
import cn.iocoder.yudao.module.erp.service.production.ErpWorkOrderService;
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
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 领料出库")
@RestController
@RequestMapping("/erp/material-picking")
@Validated
public class ErpMaterialPickingController {

    @Resource
    private ErpMaterialPickingService pickingService;
    @Resource
    private ErpWorkOrderService workOrderService;
    @Resource
    private ErpProductService productService;
    @Resource
    private ErpWarehouseService warehouseService;

    @PostMapping("/create")
    @Operation(summary = "创建领料单")
    @PreAuthorize("@ss.hasPermission('erp:material-picking:create')")
    public CommonResult<Long> createPicking(@Valid @RequestBody ErpMaterialPickingSaveReqVO createReqVO) {
        ErpMaterialPickingDO picking = ErpMaterialPickingDO.builder()
                .workOrderId(createReqVO.getWorkOrderId())
                .warehouseId(createReqVO.getWarehouseId())
                .status(0) // 草稿
                .pickDate(createReqVO.getPickDate() != null ? createReqVO.getPickDate() : LocalDate.now())
                .remark(createReqVO.getRemark())
                .build();

        // 构建领料明细项
        List<ErpMaterialPickingItemDO> items = BeanUtils.toBean(createReqVO.getItems(), ErpMaterialPickingItemDO.class);
        Long pickingId = pickingService.createPicking(picking, items);
        return success(pickingId);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新领料单状态（审核/反审核）")
    @PreAuthorize("@ss.hasPermission('erp:material-picking:update')")
    public CommonResult<Boolean> updatePickingStatus(@RequestParam("id") Long id,
                                                      @RequestParam("status") Integer status) {
        pickingService.updatePickingStatus(id, status);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得领料单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:material-picking:query')")
    public CommonResult<ErpMaterialPickingRespVO> getPicking(@RequestParam("id") Long id) {
        ErpMaterialPickingDO picking = pickingService.getPicking(id);
        if (picking == null) {
            return success(null);
        }
        ErpMaterialPickingRespVO respVO = BeanUtils.toBean(picking, ErpMaterialPickingRespVO.class);
        // 拼接工单号
        ErpWorkOrderDO workOrder = workOrderService.getWorkOrder(picking.getWorkOrderId());
        if (workOrder != null) {
            respVO.setWorkOrderNo(workOrder.getWorkOrderNo());
        }
        // 拼接仓库名称
        if (picking.getWarehouseId() != null) {
            respVO.setWarehouseName(warehouseService.getWarehouse(picking.getWarehouseId()).getName());
        }
        // 拼接领料明细
        List<ErpMaterialPickingItemDO> items = pickingService.getPickingItems(id);
        respVO.setItems(BeanUtils.toBean(items, ErpMaterialPickingRespVO.Item.class));
        respVO.getItems().forEach(item -> {
            item.setMaterialName(productService.getProduct(item.getMaterialId()).getName());
        });
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得领料单分页")
    @PreAuthorize("@ss.hasPermission('erp:material-picking:query')")
    public CommonResult<PageResult<ErpMaterialPickingRespVO>> getPickingPage(@Valid ErpMaterialPickingPageReqVO pageReqVO) {
        PageResult<ErpMaterialPickingDO> pageResult = pickingService.getPickingPage(pageReqVO);
        PageResult<ErpMaterialPickingRespVO> result = BeanUtils.toBean(pageResult, ErpMaterialPickingRespVO.class);
        result.getList().forEach(vo -> {
            ErpWorkOrderDO workOrder = workOrderService.getWorkOrder(vo.getWorkOrderId());
            if (workOrder != null) {
                vo.setWorkOrderNo(workOrder.getWorkOrderNo());
            }
        });
        return success(result);
    }

    @GetMapping("/generate-no")
    @Operation(summary = "生成领料单号")
    @PreAuthorize("@ss.hasPermission('erp:material-picking:create')")
    public CommonResult<String> generatePickingNo() {
        return success(pickingService.generatePickingNo());
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出领料单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:material-picking:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPickingExcel(@Valid ErpMaterialPickingPageReqVO pageReqVO,
                                    HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpMaterialPickingDO> list = pickingService.getPickingPage(pageReqVO).getList();
        List<ErpMaterialPickingRespVO> respList = BeanUtils.toBean(list, ErpMaterialPickingRespVO.class);
        ExcelUtils.write(response, "领料出库单.xls", "数据", ErpMaterialPickingRespVO.class, respList);
    }

}
