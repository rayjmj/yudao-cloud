package cn.iocoder.yudao.module.bpm.controller.admin.report;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplatePageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplateRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplateSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import cn.iocoder.yudao.module.bpm.framework.flowable.core.util.BpmFormFieldI18nUtils;
import cn.iocoder.yudao.module.bpm.service.report.BpmReportTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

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
    @Operation(summary = "获得汇报模板", description = "支持 lang 或 Accept-Language 返回多语言（模板名、说明、字段 label/placeholder），与工作流模块一致")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @Parameter(name = "lang", description = "语言 zh/en/ja", example = "ja")
    @PreAuthorize("@ss.hasPermission('bpm:report-template:query')")
    public CommonResult<BpmReportTemplateRespVO> getTemplate(
            @RequestParam("id") Long id,
            @RequestParam(value = "lang", required = false) String langParam,
            HttpServletRequest request) {
        BpmReportTemplateDO template = reportTemplateService.getTemplate(id);
        BpmReportTemplateRespVO vo = BeanUtils.toBean(template, BpmReportTemplateRespVO.class);
        String lang = StrUtil.isNotBlank(langParam) ? langParam : resolveLangFromRequest(request);
        if (StrUtil.isNotBlank(lang) && vo != null) {
            if (template.getNameI18n() != null) {
                vo.setName(BpmFormFieldI18nUtils.resolveMapByLang(template.getNameI18n(), lang, template.getName()));
            }
            if (template.getDescriptionI18n() != null) {
                vo.setDescription(BpmFormFieldI18nUtils.resolveMapByLang(template.getDescriptionI18n(), lang, template.getDescription()));
            }
            if (vo.getFields() != null) {
                BpmFormFieldI18nUtils.resolveReportTemplateFieldsByLang(vo.getFields(), lang);
            }
        }
        return success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "获得汇报模板分页")
    @PreAuthorize("@ss.hasPermission('bpm:report-template:query')")
    public CommonResult<PageResult<BpmReportTemplateRespVO>> getTemplatePage(@Valid BpmReportTemplatePageReqVO pageReqVO) {
        PageResult<BpmReportTemplateDO> pageResult = reportTemplateService.getTemplatePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, BpmReportTemplateRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获取启用的汇报模板列表", description = "App 端选择模板用；支持 lang 或 Accept-Language 返回多语言模板名，与工作流模块一致")
    @Parameter(name = "lang", description = "语言 zh/en/ja", example = "ja")
    public CommonResult<List<BpmReportTemplateRespVO>> getTemplateSimpleList(
            @RequestParam(value = "lang", required = false) String langParam,
            HttpServletRequest request) {
        List<BpmReportTemplateDO> list = reportTemplateService.getTemplateSimpleList();
        List<BpmReportTemplateRespVO> voList = BeanUtils.toBean(list, BpmReportTemplateRespVO.class);
        String lang = StrUtil.isNotBlank(langParam) ? langParam : resolveLangFromRequest(request);
        if (StrUtil.isNotBlank(lang) && voList != null) {
            for (int i = 0; i < voList.size(); i++) {
                BpmReportTemplateRespVO vo = voList.get(i);
                BpmReportTemplateDO doItem = list.get(i);
                if (doItem.getNameI18n() != null) {
                    vo.setName(BpmFormFieldI18nUtils.resolveMapByLang(doItem.getNameI18n(), lang, doItem.getName()));
                }
            }
        }
        return success(voList);
    }

    /** 从 Accept-Language 解析出 zh/en/ja，与 BpmProcessDefinitionController 一致 */
    private static String resolveLangFromRequest(HttpServletRequest request) {
        if (request == null) return null;
        Locale locale = request.getLocale();
        if (locale == null) return null;
        String language = locale.getLanguage();
        if (language == null) return null;
        if (language.startsWith("zh")) return "zh";
        if (language.startsWith("en")) return "en";
        if (language.startsWith("ja")) return "ja";
        return null;
    }

}
