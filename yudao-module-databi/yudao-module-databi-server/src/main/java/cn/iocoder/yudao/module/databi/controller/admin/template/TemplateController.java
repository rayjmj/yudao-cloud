package cn.iocoder.yudao.module.databi.controller.admin.template;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.template.vo.TemplateApplyReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.template.vo.TemplatePageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.template.vo.TemplateRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.template.vo.TemplateSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.template.TemplateDO;
import cn.iocoder.yudao.module.databi.service.template.TemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 模板")
@RestController
@RequestMapping("/databi/template")
@Validated
public class TemplateController {

    @Resource
    private TemplateService templateService;

    @PostMapping("/create")
    @Operation(summary = "创建模板")
    @PreAuthorize("@ss.hasPermission('databi:template:create')")
    public CommonResult<Long> createTemplate(@Valid @RequestBody TemplateSaveReqVO createReqVO) {
        return success(templateService.createTemplate(BeanUtils.toBean(createReqVO, TemplateDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新模板")
    @PreAuthorize("@ss.hasPermission('databi:template:update')")
    public CommonResult<Boolean> updateTemplate(@Valid @RequestBody TemplateSaveReqVO updateReqVO) {
        templateService.updateTemplate(BeanUtils.toBean(updateReqVO, TemplateDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除模板")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:template:delete')")
    public CommonResult<Boolean> deleteTemplate(@RequestParam("id") Long id) {
        templateService.deleteTemplate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得模板")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:template:query')")
    public CommonResult<TemplateRespVO> getTemplate(@RequestParam("id") Long id) {
        TemplateDO template = templateService.getTemplate(id);
        return success(BeanUtils.toBean(template, TemplateRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得模板分页")
    @PreAuthorize("@ss.hasPermission('databi:template:query')")
    public CommonResult<PageResult<TemplateRespVO>> getTemplatePage(@Valid TemplatePageReqVO pageReqVO) {
        PageResult<TemplateDO> pageResult = templateService.getTemplatePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TemplateRespVO.class));
    }

    @PostMapping("/export")
    @Operation(summary = "从仪表盘/大屏导出为模板")
    @Parameter(name = "resourceId", description = "资源编号", required = true, example = "1024")
    @Parameter(name = "resourceType", description = "资源类型(dashboard/screen)", required = true, example = "dashboard")
    @PreAuthorize("@ss.hasPermission('databi:template:create')")
    public CommonResult<Long> exportTemplate(@RequestParam("resourceId") Long resourceId,
                                             @RequestParam("resourceType") String resourceType) {
        Long templateId;
        if ("screen".equals(resourceType)) {
            templateId = templateService.exportFromScreen(resourceId);
        } else {
            templateId = templateService.exportFromDashboard(resourceId);
        }
        return success(templateId);
    }

    @PostMapping("/apply")
    @Operation(summary = "应用模板")
    @PreAuthorize("@ss.hasPermission('databi:template:create')")
    public CommonResult<Long> applyTemplate(@Valid @RequestBody TemplateApplyReqVO reqVO) {
        return success(templateService.applyTemplate(reqVO.getTemplateId(), reqVO.getDatasourceId(), reqVO.getFieldMapping()));
    }

}
