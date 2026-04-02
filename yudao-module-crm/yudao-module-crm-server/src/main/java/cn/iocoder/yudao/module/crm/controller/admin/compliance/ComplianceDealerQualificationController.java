package cn.iocoder.yudao.module.crm.controller.admin.compliance;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification.ComplianceDealerQualificationPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification.ComplianceDealerQualificationRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification.ComplianceDealerQualificationSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceDealerQualificationDO;
import cn.iocoder.yudao.module.crm.service.compliance.ComplianceDealerQualificationService;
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

@Tag(name = "管理后台 - CRM 经销商资质")
@RestController
@RequestMapping("/crm/compliance/dealer-qualification")
@Validated
public class ComplianceDealerQualificationController {

    @Resource
    private ComplianceDealerQualificationService dealerQualificationService;

    @PostMapping("/create")
    @Operation(summary = "创建经销商资质")
    @PreAuthorize("@ss.hasPermission('crm:compliance-dealer-qualification:create')")
    public CommonResult<Long> createDealerQualification(@Valid @RequestBody ComplianceDealerQualificationSaveReqVO createReqVO) {
        return success(dealerQualificationService.createDealerQualification(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新经销商资质")
    @PreAuthorize("@ss.hasPermission('crm:compliance-dealer-qualification:update')")
    public CommonResult<Boolean> updateDealerQualification(@Valid @RequestBody ComplianceDealerQualificationSaveReqVO updateReqVO) {
        dealerQualificationService.updateDealerQualification(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除经销商资质")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:compliance-dealer-qualification:delete')")
    public CommonResult<Boolean> deleteDealerQualification(@RequestParam("id") Long id) {
        dealerQualificationService.deleteDealerQualification(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得经销商资质")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:compliance-dealer-qualification:query')")
    public CommonResult<ComplianceDealerQualificationRespVO> getDealerQualification(@RequestParam("id") Long id) {
        ComplianceDealerQualificationDO qualification = dealerQualificationService.getDealerQualification(id);
        return success(BeanUtils.toBean(qualification, ComplianceDealerQualificationRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得经销商资质分页")
    @PreAuthorize("@ss.hasPermission('crm:compliance-dealer-qualification:query')")
    public CommonResult<PageResult<ComplianceDealerQualificationRespVO>> getDealerQualificationPage(@Valid ComplianceDealerQualificationPageReqVO pageVO) {
        PageResult<ComplianceDealerQualificationDO> pageResult = dealerQualificationService.getDealerQualificationPage(pageVO);
        return success(BeanUtils.toBean(pageResult, ComplianceDealerQualificationRespVO.class));
    }

    @GetMapping("/list-by-dealer")
    @Operation(summary = "获得经销商的资质列表")
    @Parameter(name = "dealerId", description = "经销商编号", required = true, example = "300")
    @PreAuthorize("@ss.hasPermission('crm:compliance-dealer-qualification:query')")
    public CommonResult<List<ComplianceDealerQualificationRespVO>> getDealerQualificationListByDealerId(@RequestParam("dealerId") Long dealerId) {
        List<ComplianceDealerQualificationDO> list = dealerQualificationService.getDealerQualificationListByDealerId(dealerId);
        return success(BeanUtils.toBean(list, ComplianceDealerQualificationRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出经销商资质 Excel")
    @PreAuthorize("@ss.hasPermission('crm:compliance-dealer-qualification:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDealerQualificationExcel(@Valid ComplianceDealerQualificationPageReqVO exportReqVO,
                                               HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ComplianceDealerQualificationDO> list = dealerQualificationService.getDealerQualificationPage(exportReqVO).getList();
        ExcelUtils.write(response, "经销商资质.xls", "数据", ComplianceDealerQualificationRespVO.class,
                BeanUtils.toBean(list, ComplianceDealerQualificationRespVO.class));
    }

}
