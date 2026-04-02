package cn.iocoder.yudao.module.erp.controller.admin.stock;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch.ErpProductBatchPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch.ErpProductBatchRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch.ErpProductBatchSaveReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpProductBatchDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erp.service.stock.ErpProductBatchService;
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
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

@Tag(name = "管理后台 - ERP 产品批次")
@RestController
@RequestMapping("/erp/product-batch")
@Validated
public class ErpProductBatchController {

    @Resource
    private ErpProductBatchService productBatchService;
    @Resource
    private ErpProductService productService;

    @PostMapping("/create")
    @Operation(summary = "创建产品批次")
    @PreAuthorize("@ss.hasPermission('erp:product-batch:create')")
    public CommonResult<Long> createProductBatch(@Valid @RequestBody ErpProductBatchSaveReqVO createReqVO) {
        return success(productBatchService.createProductBatch(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新产品批次")
    @PreAuthorize("@ss.hasPermission('erp:product-batch:update')")
    public CommonResult<Boolean> updateProductBatch(@Valid @RequestBody ErpProductBatchSaveReqVO updateReqVO) {
        productBatchService.updateProductBatch(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除产品批次")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:product-batch:delete')")
    public CommonResult<Boolean> deleteProductBatch(@RequestParam("id") Long id) {
        productBatchService.deleteProductBatch(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得产品批次")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:product-batch:query')")
    public CommonResult<ErpProductBatchRespVO> getProductBatch(@RequestParam("id") Long id) {
        ErpProductBatchDO batch = productBatchService.getProductBatch(id);
        ErpProductBatchRespVO respVO = BeanUtils.toBean(batch, ErpProductBatchRespVO.class);
        if (respVO != null && batch.getProductId() != null) {
            ErpProductDO product = productService.getProduct(batch.getProductId());
            if (product != null) {
                respVO.setProductName(product.getName());
            }
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得产品批次分页")
    @PreAuthorize("@ss.hasPermission('erp:product-batch:query')")
    public CommonResult<PageResult<ErpProductBatchRespVO>> getProductBatchPage(@Valid ErpProductBatchPageReqVO pageReqVO) {
        PageResult<ErpProductBatchDO> pageResult = productBatchService.getProductBatchPage(pageReqVO);
        // 拼接产品名称
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(
                convertSet(pageResult.getList(), ErpProductBatchDO::getProductId));
        PageResult<ErpProductBatchRespVO> result = BeanUtils.toBean(pageResult, ErpProductBatchRespVO.class);
        result.getList().forEach(vo -> {
            ErpProductRespVO product = productMap.get(vo.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
            }
        });
        return success(result);
    }

    @GetMapping("/list-by-product")
    @Operation(summary = "获得产品的可用批次列表（FIFO排序）")
    @Parameter(name = "productId", description = "产品编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:product-batch:query')")
    public CommonResult<List<ErpProductBatchRespVO>> getAvailableBatches(@RequestParam("productId") Long productId) {
        List<ErpProductBatchDO> list = productBatchService.getAvailableBatchesFifo(productId);
        return success(BeanUtils.toBean(list, ErpProductBatchRespVO.class));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新批次状态（锁定/解锁）")
    @Parameter(name = "id", description = "编号", required = true)
    @Parameter(name = "status", description = "状态", required = true)
    @PreAuthorize("@ss.hasPermission('erp:product-batch:update')")
    public CommonResult<Boolean> updateBatchStatus(@RequestParam("id") Long id,
                                                   @RequestParam("status") Integer status) {
        productBatchService.updateBatchStatus(id, status);
        return success(true);
    }

    @GetMapping("/generate-no")
    @Operation(summary = "生成批次号")
    @PreAuthorize("@ss.hasPermission('erp:product-batch:create')")
    public CommonResult<String> generateBatchNo() {
        return success(productBatchService.generateBatchNo());
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出产品批次 Excel")
    @PreAuthorize("@ss.hasPermission('erp:product-batch:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProductBatchExcel(@Valid ErpProductBatchPageReqVO pageReqVO,
                                        HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpProductBatchDO> list = productBatchService.getProductBatchPage(pageReqVO).getList();
        ExcelUtils.write(response, "产品批次.xls", "数据", ErpProductBatchRespVO.class,
                BeanUtils.toBean(list, ErpProductBatchRespVO.class));
    }

}
