package cn.iocoder.yudao.module.crm.controller.admin.compliance;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent.ComplianceAdverseEventPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent.ComplianceAdverseEventRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent.ComplianceAdverseEventSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceAdverseEventDO;
import cn.iocoder.yudao.module.crm.service.compliance.ComplianceAdverseEventService;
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

@Tag(name = "管理后台 - CRM 不良事件")
@RestController
@RequestMapping("/crm/compliance/adverse-event")
@Validated
public class ComplianceAdverseEventController {

    @Resource
    private ComplianceAdverseEventService adverseEventService;

    @PostMapping("/create")
    @Operation(summary = "创建不良事件")
    @PreAuthorize("@ss.hasPermission('crm:compliance-adverse-event:create')")
    public CommonResult<Long> createAdverseEvent(@Valid @RequestBody ComplianceAdverseEventSaveReqVO createReqVO) {
        return success(adverseEventService.createAdverseEvent(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新不良事件")
    @PreAuthorize("@ss.hasPermission('crm:compliance-adverse-event:update')")
    public CommonResult<Boolean> updateAdverseEvent(@Valid @RequestBody ComplianceAdverseEventSaveReqVO updateReqVO) {
        adverseEventService.updateAdverseEvent(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除不良事件")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:compliance-adverse-event:delete')")
    public CommonResult<Boolean> deleteAdverseEvent(@RequestParam("id") Long id) {
        adverseEventService.deleteAdverseEvent(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得不良事件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:compliance-adverse-event:query')")
    public CommonResult<ComplianceAdverseEventRespVO> getAdverseEvent(@RequestParam("id") Long id) {
        ComplianceAdverseEventDO adverseEvent = adverseEventService.getAdverseEvent(id);
        return success(BeanUtils.toBean(adverseEvent, ComplianceAdverseEventRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得不良事件分页")
    @PreAuthorize("@ss.hasPermission('crm:compliance-adverse-event:query')")
    public CommonResult<PageResult<ComplianceAdverseEventRespVO>> getAdverseEventPage(@Valid ComplianceAdverseEventPageReqVO pageVO) {
        PageResult<ComplianceAdverseEventDO> pageResult = adverseEventService.getAdverseEventPage(pageVO);
        return success(BeanUtils.toBean(pageResult, ComplianceAdverseEventRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出不良事件 Excel")
    @PreAuthorize("@ss.hasPermission('crm:compliance-adverse-event:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAdverseEventExcel(@Valid ComplianceAdverseEventPageReqVO exportReqVO,
                                        HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ComplianceAdverseEventDO> list = adverseEventService.getAdverseEventPage(exportReqVO).getList();
        ExcelUtils.write(response, "不良事件.xls", "数据", ComplianceAdverseEventRespVO.class,
                BeanUtils.toBean(list, ComplianceAdverseEventRespVO.class));
    }

}
