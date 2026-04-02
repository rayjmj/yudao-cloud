package cn.iocoder.yudao.module.erp.controller.admin.production;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder.ErpWorkOrderPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder.ErpWorkOrderRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder.ErpWorkOrderSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderItemDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erp.service.production.ErpBomService;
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
import java.math.BigDecimal;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 生产工单")
@RestController
@RequestMapping("/erp/work-order")
@Validated
public class ErpWorkOrderController {

    @Resource
    private ErpWorkOrderService workOrderService;
    @Resource
    private ErpProductService productService;
    @Resource
    private ErpBomService bomService;
    @Resource
    private ErpWarehouseService warehouseService;

    @PostMapping("/create")
    @Operation(summary = "创建生产工单")
    @PreAuthorize("@ss.hasPermission('erp:work-order:create')")
    public CommonResult<Long> createWorkOrder(@Valid @RequestBody ErpWorkOrderSaveReqVO createReqVO) {
        ErpWorkOrderDO workOrder = ErpWorkOrderDO.builder()
                .productId(createReqVO.getProductId())
                .bomId(createReqVO.getBomId())
                .planQuantity(createReqVO.getPlanQuantity())
                .completedQuantity(BigDecimal.ZERO)
                .warehouseId(createReqVO.getWarehouseId())
                .planStartDate(createReqVO.getPlanStartDate())
                .planEndDate(createReqVO.getPlanEndDate())
                .status(0) // 草稿
                .sourceType(0) // 手动
                .remark(createReqVO.getRemark())
                .build();
        return success(workOrderService.createWorkOrder(workOrder));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新工单状态")
    @PreAuthorize("@ss.hasPermission('erp:work-order:update')")
    public CommonResult<Boolean> updateWorkOrderStatus(@RequestParam("id") Long id,
                                                        @RequestParam("status") Integer status) {
        workOrderService.updateWorkOrderStatus(id, status);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得生产工单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:work-order:query')")
    public CommonResult<ErpWorkOrderRespVO> getWorkOrder(@RequestParam("id") Long id) {
        ErpWorkOrderDO workOrder = workOrderService.getWorkOrder(id);
        if (workOrder == null) {
            return success(null);
        }
        ErpWorkOrderRespVO respVO = BeanUtils.toBean(workOrder, ErpWorkOrderRespVO.class);
        // 拼接产品名称
        respVO.setProductName(productService.getProduct(workOrder.getProductId()).getName());
        // 拼接BOM编号
        ErpBomDO bom = bomService.getBom(workOrder.getBomId());
        if (bom != null) {
            respVO.setBomNo(bom.getBomNo());
        }
        // 拼接仓库名称
        if (workOrder.getWarehouseId() != null) {
            respVO.setWarehouseName(warehouseService.getWarehouse(workOrder.getWarehouseId()).getName());
        }
        // 拼接物料明细
        List<ErpWorkOrderItemDO> items = workOrderService.getWorkOrderItems(id);
        respVO.setItems(BeanUtils.toBean(items, ErpWorkOrderRespVO.Item.class));
        respVO.getItems().forEach(item -> {
            item.setMaterialName(productService.getProduct(item.getMaterialId()).getName());
        });
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得生产工单分页")
    @PreAuthorize("@ss.hasPermission('erp:work-order:query')")
    public CommonResult<PageResult<ErpWorkOrderRespVO>> getWorkOrderPage(@Valid ErpWorkOrderPageReqVO pageReqVO) {
        PageResult<ErpWorkOrderDO> pageResult = workOrderService.getWorkOrderPage(pageReqVO);
        PageResult<ErpWorkOrderRespVO> result = BeanUtils.toBean(pageResult, ErpWorkOrderRespVO.class);
        result.getList().forEach(vo -> {
            vo.setProductName(productService.getProduct(vo.getProductId()).getName());
        });
        return success(result);
    }

    @GetMapping("/generate-no")
    @Operation(summary = "生成工单编号")
    @PreAuthorize("@ss.hasPermission('erp:work-order:create')")
    public CommonResult<String> generateWorkOrderNo() {
        return success(workOrderService.generateWorkOrderNo());
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出生产工单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:work-order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWorkOrderExcel(@Valid ErpWorkOrderPageReqVO pageReqVO,
                                      HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpWorkOrderDO> list = workOrderService.getWorkOrderPage(pageReqVO).getList();
        List<ErpWorkOrderRespVO> respList = BeanUtils.toBean(list, ErpWorkOrderRespVO.class);
        ExcelUtils.write(response, "生产工单.xls", "数据", ErpWorkOrderRespVO.class, respList);
    }

}
