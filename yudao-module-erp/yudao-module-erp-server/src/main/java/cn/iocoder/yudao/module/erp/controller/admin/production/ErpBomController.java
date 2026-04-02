package cn.iocoder.yudao.module.erp.controller.admin.production;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.bom.ErpBomPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.bom.ErpBomRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.bom.ErpBomSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomItemDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erp.service.production.ErpBomService;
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

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP BOM（物料清单）")
@RestController
@RequestMapping("/erp/bom")
@Validated
public class ErpBomController {

    @Resource
    private ErpBomService bomService;
    @Resource
    private ErpProductService productService;

    @PostMapping("/create")
    @Operation(summary = "创建BOM")
    @PreAuthorize("@ss.hasPermission('erp:bom:create')")
    public CommonResult<Long> createBom(@Valid @RequestBody ErpBomSaveReqVO createReqVO) {
        ErpBomDO bom = BeanUtils.toBean(createReqVO, ErpBomDO.class);
        List<ErpBomItemDO> items = BeanUtils.toBean(createReqVO.getItems(), ErpBomItemDO.class);
        return success(bomService.createBom(bom, items));
    }

    @PutMapping("/update")
    @Operation(summary = "更新BOM")
    @PreAuthorize("@ss.hasPermission('erp:bom:update')")
    public CommonResult<Boolean> updateBom(@Valid @RequestBody ErpBomSaveReqVO updateReqVO) {
        ErpBomDO bom = BeanUtils.toBean(updateReqVO, ErpBomDO.class);
        List<ErpBomItemDO> items = BeanUtils.toBean(updateReqVO.getItems(), ErpBomItemDO.class);
        bomService.updateBom(bom, items);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除BOM")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bom:delete')")
    public CommonResult<Boolean> deleteBom(@RequestParam("id") Long id) {
        bomService.deleteBom(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得BOM")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bom:query')")
    public CommonResult<ErpBomRespVO> getBom(@RequestParam("id") Long id) {
        ErpBomDO bom = bomService.getBom(id);
        if (bom == null) {
            return success(null);
        }
        ErpBomRespVO respVO = BeanUtils.toBean(bom, ErpBomRespVO.class);
        // 拼接产品名称
        respVO.setProductName(productService.getProduct(bom.getProductId()).getName());
        // 拼接物料明细
        List<ErpBomItemDO> items = bomService.getBomItems(id);
        respVO.setItems(BeanUtils.toBean(items, ErpBomRespVO.Item.class));
        respVO.getItems().forEach(item -> {
            item.setMaterialName(productService.getProduct(item.getMaterialId()).getName());
        });
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得BOM分页")
    @PreAuthorize("@ss.hasPermission('erp:bom:query')")
    public CommonResult<PageResult<ErpBomRespVO>> getBomPage(@Valid ErpBomPageReqVO pageReqVO) {
        PageResult<ErpBomDO> pageResult = bomService.getBomPage(pageReqVO);
        PageResult<ErpBomRespVO> result = BeanUtils.toBean(pageResult, ErpBomRespVO.class);
        result.getList().forEach(vo -> {
            vo.setProductName(productService.getProduct(vo.getProductId()).getName());
        });
        return success(result);
    }

    @GetMapping("/generate-no")
    @Operation(summary = "生成BOM编号")
    @PreAuthorize("@ss.hasPermission('erp:bom:create')")
    public CommonResult<String> generateBomNo() {
        return success(bomService.generateBomNo());
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出BOM Excel")
    @PreAuthorize("@ss.hasPermission('erp:bom:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportBomExcel(@Valid ErpBomPageReqVO pageReqVO,
                                HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpBomDO> list = bomService.getBomPage(pageReqVO).getList();
        List<ErpBomRespVO> respList = BeanUtils.toBean(list, ErpBomRespVO.class);
        ExcelUtils.write(response, "BOM物料清单.xls", "数据", ErpBomRespVO.class, respList);
    }

}
