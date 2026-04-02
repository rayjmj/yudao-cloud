package cn.iocoder.yudao.module.erp.controller.admin.quality;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.*;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityInspectionDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityInspectionItemDO;
import cn.iocoder.yudao.module.erp.service.quality.ErpQualityInspectionService;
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

@Tag(name = "管理后台 - ERP 质检单")
@RestController
@RequestMapping("/erp/quality-inspection")
@Validated
public class ErpQualityInspectionController {

    @Resource
    private ErpQualityInspectionService inspectionService;

    @PostMapping("/create")
    @Operation(summary = "创建质检单")
    @PreAuthorize("@ss.hasPermission('erp:quality-inspection:create')")
    public CommonResult<Long> createInspection(@Valid @RequestBody ErpQualityInspectionSaveReqVO createReqVO) {
        return success(inspectionService.createInspection(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新质检单")
    @PreAuthorize("@ss.hasPermission('erp:quality-inspection:update')")
    public CommonResult<Boolean> updateInspection(@Valid @RequestBody ErpQualityInspectionSaveReqVO updateReqVO) {
        inspectionService.updateInspection(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除质检单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:quality-inspection:delete')")
    public CommonResult<Boolean> deleteInspection(@RequestParam("id") Long id) {
        inspectionService.deleteInspection(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得质检单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:quality-inspection:query')")
    public CommonResult<ErpQualityInspectionRespVO> getInspection(@RequestParam("id") Long id) {
        ErpQualityInspectionDO inspection = inspectionService.getInspection(id);
        ErpQualityInspectionRespVO respVO = BeanUtils.toBean(inspection, ErpQualityInspectionRespVO.class);
        if (respVO != null) {
            List<ErpQualityInspectionItemDO> items = inspectionService.getInspectionItemsByInspectionId(id);
            respVO.setItems(BeanUtils.toBean(items, ErpQualityInspectionRespVO.Item.class));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得质检单分页")
    @PreAuthorize("@ss.hasPermission('erp:quality-inspection:query')")
    public CommonResult<PageResult<ErpQualityInspectionRespVO>> getInspectionPage(@Valid ErpQualityInspectionPageReqVO pageReqVO) {
        PageResult<ErpQualityInspectionDO> pageResult = inspectionService.getInspectionPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpQualityInspectionRespVO.class));
    }

}
