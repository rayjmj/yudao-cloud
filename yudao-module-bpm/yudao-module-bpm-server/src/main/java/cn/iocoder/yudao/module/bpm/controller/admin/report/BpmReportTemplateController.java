package cn.iocoder.yudao.module.bpm.controller.admin.report;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplatePageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplateRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplateSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import cn.iocoder.yudao.module.bpm.service.report.BpmReportTemplateService;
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

@Tag(name = "管理后台 - 汇报模板")
@RestController
@RequestMapping("/bpm/report-template")
@Validated
public class BpmReportTemplateController {

    @Resource
    private BpmReportTemplateService reportTemplateService;

    @PostMapping("/create")
    @Operation(summary = "创建汇报模板")
    @PreAuthorize("@ss.hasPermission('bpm:report-template:create')")
    public CommonResult<Long> createTemplate(@Valid @RequestBody BpmReportTemplateSaveReqVO createReqVO) {
        return success(reportTemplateService.createTemplate(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新汇报模板")
    @PreAuthorize("@ss.hasPermission('bpm:report-template:update')")
    public CommonResult<Boolean> updateTemplate(@Valid @RequestBody BpmReportTemplateSaveReqVO updateReqVO) {
        reportTemplateService.updateTemplate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除汇报模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:report-template:delete')")
    public CommonResult<Boolean> deleteTemplate(@RequestParam("id") Long id) {
        reportTemplateService.deleteTemplate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得汇报模板")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('bpm:report-template:query')")
    public CommonResult<BpmReportTemplateRespVO> getTemplate(@RequestParam("id") Long id) {
        BpmReportTemplateDO template = reportTemplateService.getTemplate(id);
        return success(BeanUtils.toBean(template, BpmReportTemplateRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得汇报模板分页")
    @PreAuthorize("@ss.hasPermission('bpm:report-template:query')")
    public CommonResult<PageResult<BpmReportTemplateRespVO>> getTemplatePage(@Valid BpmReportTemplatePageReqVO pageReqVO) {
        PageResult<BpmReportTemplateDO> pageResult = reportTemplateService.getTemplatePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, BpmReportTemplateRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获取启用的汇报模板列表", description = "App 端选择模板用")
    public CommonResult<List<BpmReportTemplateRespVO>> getTemplateSimpleList() {
        List<BpmReportTemplateDO> list = reportTemplateService.getTemplateSimpleList();
        return success(BeanUtils.toBean(list, BpmReportTemplateRespVO.class));
    }

}
