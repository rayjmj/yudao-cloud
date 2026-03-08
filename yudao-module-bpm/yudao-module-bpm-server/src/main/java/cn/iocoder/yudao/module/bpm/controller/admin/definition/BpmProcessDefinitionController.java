package cn.iocoder.yudao.module.bpm.controller.admin.definition;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.definition.vo.process.BpmProcessDefinitionPageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.definition.vo.process.BpmProcessDefinitionRespVO;
import cn.iocoder.yudao.module.bpm.convert.definition.BpmProcessDefinitionConvert;
import cn.iocoder.yudao.module.bpm.dal.dataobject.definition.BpmCategoryDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.definition.BpmFormDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.definition.BpmProcessDefinitionInfoDO;
import cn.iocoder.yudao.module.bpm.service.definition.BpmCategoryService;
import cn.iocoder.yudao.module.bpm.service.definition.BpmFormService;
import cn.iocoder.yudao.module.bpm.framework.flowable.core.util.BpmFormFieldI18nUtils;
import cn.iocoder.yudao.module.bpm.service.definition.BpmProcessDefinitionService;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.common.engine.impl.db.SuspensionState;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 流程定义")
@RestController
@RequestMapping("/bpm/process-definition")
@Validated
public class BpmProcessDefinitionController {

    @Resource
    private BpmProcessDefinitionService processDefinitionService;
    @Resource
    private BpmFormService formService;
    @Resource
    private BpmCategoryService categoryService;

    @GetMapping("/page")
    @Operation(summary = "获得流程定义分页")
    @PreAuthorize("@ss.hasPermission('bpm:process-definition:query')")
    public CommonResult<PageResult<BpmProcessDefinitionRespVO>> getProcessDefinitionPage(
            BpmProcessDefinitionPageReqVO pageReqVO) {
        PageResult<ProcessDefinition> pageResult = processDefinitionService.getProcessDefinitionPage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        // 获得 Category Map
        Map<String, BpmCategoryDO> categoryMap = categoryService.getCategoryMap(
                convertSet(pageResult.getList(), ProcessDefinition::getCategory));
        // 获得 Deployment Map
        Map<String, Deployment> deploymentMap = processDefinitionService.getDeploymentMap(
                convertSet(pageResult.getList(), ProcessDefinition::getDeploymentId));
        // 获得 BpmProcessDefinitionInfoDO Map
        Map<String, BpmProcessDefinitionInfoDO> processDefinitionMap = processDefinitionService.getProcessDefinitionInfoMap(
                convertSet(pageResult.getList(), ProcessDefinition::getId));
        // 获得 Form Map
        Map<Long, BpmFormDO> formMap = formService.getFormMap(
               convertSet(processDefinitionMap.values(), BpmProcessDefinitionInfoDO::getFormId));
        return success(BpmProcessDefinitionConvert.INSTANCE.buildProcessDefinitionPage(
                pageResult, deploymentMap, processDefinitionMap, formMap, categoryMap));
    }

    @GetMapping ("/list")
    @Operation(summary = "获得流程定义列表", description = "支持 lang 或 Accept-Language 对 formFields 做多语言解析")
    @Parameter(name = "suspensionState", description = "挂起状态", required = true, example = "1") // 参见 Flowable SuspensionState 枚举
    @Parameter(name = "lang", description = "语言 zh/en/ja", example = "ja")
    public CommonResult<List<BpmProcessDefinitionRespVO>> getProcessDefinitionList(
            @RequestParam("suspensionState") Integer suspensionState,
            @RequestParam(value = "lang", required = false) String langParam,
            HttpServletRequest request) {
        // 1.1 获得开启的流程定义
        List<ProcessDefinition> list = processDefinitionService.getProcessDefinitionListBySuspensionState(suspensionState);
        if (CollUtil.isEmpty(list)) {
            return success(Collections.emptyList());
        }
        // 1.2 移除不可见的流程定义
        Map<String, BpmProcessDefinitionInfoDO> processDefinitionMap = processDefinitionService.getProcessDefinitionInfoMap(
                convertSet(list, ProcessDefinition::getId));
        Long userId = getLoginUserId();
        list.removeIf(processDefinition -> {
            BpmProcessDefinitionInfoDO processDefinitionInfo = processDefinitionMap.get(processDefinition.getId());
            return processDefinitionInfo == null // 不存在
                    || Boolean.FALSE.equals(processDefinitionInfo.getVisible()) // visible 不可见
                    || !processDefinitionService.canUserStartProcessDefinition(processDefinitionInfo, userId); // 无权限发起
        });

        // 2. 分类 Map（用于 categoryName 及多语言）
        Map<String, BpmCategoryDO> categoryMap = categoryService.getCategoryMap(convertSet(list, ProcessDefinition::getCategory));
        List<BpmProcessDefinitionRespVO> result = BpmProcessDefinitionConvert.INSTANCE.buildProcessDefinitionList(
                list, null, processDefinitionMap, null, categoryMap);
        String lang = StrUtil.isNotBlank(langParam) ? langParam : resolveLangFromRequest(request);
        if (result != null) {
            for (BpmProcessDefinitionRespVO vo : result) {
                if (vo == null) continue;
                if (StrUtil.isNotBlank(lang)) {
                    BpmProcessDefinitionInfoDO info = processDefinitionMap.get(vo.getId());
                    if (info != null) {
                        if (info.getNameI18n() != null) {
                            vo.setName(BpmFormFieldI18nUtils.resolveMapByLang(info.getNameI18n(), lang, vo.getName()));
                        }
                        if (info.getDescriptionI18n() != null) {
                            vo.setDescription(BpmFormFieldI18nUtils.resolveMapByLang(info.getDescriptionI18n(), lang, vo.getDescription()));
                        }
                    }
                    BpmCategoryDO cat = vo.getCategory() != null ? categoryMap.get(vo.getCategory()) : null;
                    if (cat != null && cat.getNameI18n() != null) {
                        vo.setCategoryName(BpmFormFieldI18nUtils.resolveMapByLang(cat.getNameI18n(), lang, cat.getName()));
                    }
                }
                if (StrUtil.isNotBlank(lang) && CollUtil.isNotEmpty(vo.getFormFields())) {
                    vo.setFormFields(BpmFormFieldI18nUtils.resolveFormFieldsByLang(vo.getFormFields(), lang));
                }
            }
        }
        return success(result);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得流程定义精简列表", description = "只包含未挂起的流程，主要用于前端的下拉选项")
    public CommonResult<List<BpmProcessDefinitionRespVO>> getSimpleProcessDefinitionList() {
        // 只查询未挂起的流程
        List<ProcessDefinition> list = processDefinitionService.getProcessDefinitionListBySuspensionState(
                SuspensionState.ACTIVE.getStateCode());
        // 拼接 VO 返回，只返回 id、name、key
        return success(convertList(list, definition -> new BpmProcessDefinitionRespVO()
                .setId(definition.getId()).setName(definition.getName()).setKey(definition.getKey())));
    }

    @GetMapping ("/get")
    @Operation(summary = "获得流程定义", description = "支持 lang 或 Accept-Language 返回多语言表单（formFields 中 titleI18n/placeholderI18n/options[].labelI18n 会解析为对应语言）")
    @Parameter(name = "id", description = "流程编号", required = true, example = "1024")
    @Parameter(name = "key", description = "流程定义标识", required = true, example = "1024")
    @Parameter(name = "lang", description = "语言 zh/en/ja，不传则使用 Accept-Language 或返回原文", example = "ja")
    public CommonResult<BpmProcessDefinitionRespVO> getProcessDefinition(
            @RequestParam(value = "id", required = false) String id,
            @RequestParam(value = "key", required = false) String key,
            @RequestParam(value = "lang", required = false) String langParam,
            HttpServletRequest request) {
        ProcessDefinition processDefinition = id != null ? processDefinitionService.getProcessDefinition(id)
                : processDefinitionService.getActiveProcessDefinition(key);
        if (processDefinition == null) {
            return success(null);
        }
        BpmProcessDefinitionInfoDO processDefinitionInfo = processDefinitionService.getProcessDefinitionInfo(processDefinition.getId());
        BpmnModel bpmnModel = processDefinitionService.getProcessDefinitionBpmnModel(processDefinition.getId());
        BpmCategoryDO category = processDefinition.getCategory() != null
                ? categoryService.getCategoryMap(Collections.singleton(processDefinition.getCategory())).get(processDefinition.getCategory())
                : null;
        BpmProcessDefinitionRespVO resp = BpmProcessDefinitionConvert.INSTANCE.buildProcessDefinition(
                processDefinition, null, processDefinitionInfo, null, category, bpmnModel);
        String lang = StrUtil.isNotBlank(langParam) ? langParam : resolveLangFromRequest(request);
        if (StrUtil.isNotBlank(lang) && resp != null) {
            if (processDefinitionInfo != null) {
                if (processDefinitionInfo.getNameI18n() != null) {
                    resp.setName(BpmFormFieldI18nUtils.resolveMapByLang(processDefinitionInfo.getNameI18n(), lang, resp.getName()));
                }
                if (processDefinitionInfo.getDescriptionI18n() != null) {
                    resp.setDescription(BpmFormFieldI18nUtils.resolveMapByLang(processDefinitionInfo.getDescriptionI18n(), lang, resp.getDescription()));
                }
            }
            if (category != null && category.getNameI18n() != null) {
                resp.setCategoryName(BpmFormFieldI18nUtils.resolveMapByLang(category.getNameI18n(), lang, category.getName()));
            }
            if (CollUtil.isNotEmpty(resp.getFormFields())) {
                resp.setFormFields(BpmFormFieldI18nUtils.resolveFormFieldsByLang(resp.getFormFields(), lang));
            }
        }
        return success(resp);
    }

    /** 从 Accept-Language 解析出 zh/en/ja */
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
