package cn.iocoder.yudao.module.crm.controller.admin.compliance;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace.ComplianceUdiTracePageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace.ComplianceUdiTraceRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace.ComplianceUdiTraceSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceUdiTraceDO;
import cn.iocoder.yudao.module.crm.service.compliance.ComplianceUdiTraceService;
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

@Tag(name = "管理后台 - CRM UDI追溯")
@RestController
@RequestMapping("/crm/compliance/udi-trace")
@Validated
public class ComplianceUdiTraceController {

    @Resource
    private ComplianceUdiTraceService udiTraceService;

    @PostMapping("/create")
    @Operation(summary = "创建UDI追溯记录")
    @PreAuthorize("@ss.hasPermission('crm:compliance-udi-trace:create')")
    public CommonResult<Long> createUdiTrace(@Valid @RequestBody ComplianceUdiTraceSaveReqVO createReqVO) {
        return success(udiTraceService.createUdiTrace(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新UDI追溯记录")
    @PreAuthorize("@ss.hasPermission('crm:compliance-udi-trace:update')")
    public CommonResult<Boolean> updateUdiTrace(@Valid @RequestBody ComplianceUdiTraceSaveReqVO updateReqVO) {
        udiTraceService.updateUdiTrace(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除UDI追溯记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:compliance-udi-trace:delete')")
    public CommonResult<Boolean> deleteUdiTrace(@RequestParam("id") Long id) {
        udiTraceService.deleteUdiTrace(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得UDI追溯记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:compliance-udi-trace:query')")
    public CommonResult<ComplianceUdiTraceRespVO> getUdiTrace(@RequestParam("id") Long id) {
        ComplianceUdiTraceDO udiTrace = udiTraceService.getUdiTrace(id);
        return success(BeanUtils.toBean(udiTrace, ComplianceUdiTraceRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得UDI追溯分页")
    @PreAuthorize("@ss.hasPermission('crm:compliance-udi-trace:query')")
    public CommonResult<PageResult<ComplianceUdiTraceRespVO>> getUdiTracePage(@Valid ComplianceUdiTracePageReqVO pageVO) {
        PageResult<ComplianceUdiTraceDO> pageResult = udiTraceService.getUdiTracePage(pageVO);
        return success(BeanUtils.toBean(pageResult, ComplianceUdiTraceRespVO.class));
    }

    @GetMapping("/list-by-batch")
    @Operation(summary = "根据批次号获取UDI追溯列表")
    @Parameter(name = "batchNo", description = "批次号", required = true, example = "L001")
    @PreAuthorize("@ss.hasPermission('crm:compliance-udi-trace:query')")
    public CommonResult<List<ComplianceUdiTraceRespVO>> getUdiTraceListByBatchNo(@RequestParam("batchNo") String batchNo) {
        List<ComplianceUdiTraceDO> list = udiTraceService.getUdiTraceListByBatchNo(batchNo);
        return success(BeanUtils.toBean(list, ComplianceUdiTraceRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出UDI追溯 Excel")
    @PreAuthorize("@ss.hasPermission('crm:compliance-udi-trace:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportUdiTraceExcel(@Valid ComplianceUdiTracePageReqVO exportReqVO,
                                    HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ComplianceUdiTraceDO> list = udiTraceService.getUdiTracePage(exportReqVO).getList();
        ExcelUtils.write(response, "UDI追溯.xls", "数据", ComplianceUdiTraceRespVO.class,
                BeanUtils.toBean(list, ComplianceUdiTraceRespVO.class));
    }

}
