package cn.iocoder.yudao.module.bpm.controller.admin.definition;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.definition.vo.category.BpmCategoryPageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.definition.vo.category.BpmCategoryRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.definition.vo.category.BpmCategorySaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.definition.BpmCategoryDO;
import cn.iocoder.yudao.module.bpm.framework.flowable.core.util.BpmFormFieldI18nUtils;
import cn.iocoder.yudao.module.bpm.service.definition.BpmCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

@Tag(name = "管理后台 - BPM 流程分类")
@RestController
@RequestMapping("/bpm/category")
@Validated
public class BpmCategoryController {

    @Resource
    private BpmCategoryService categoryService;

    @PostMapping("/create")
    @Operation(summary = "创建流程分类")
    @PreAuthorize("@ss.hasPermission('bpm:category:create')")
    public CommonResult<Long> createCategory(@Valid @RequestBody BpmCategorySaveReqVO createReqVO) {
        return success(categoryService.createCategory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新流程分类")
    @PreAuthorize("@ss.hasPermission('bpm:category:update')")
    public CommonResult<Boolean> updateCategory(@Valid @RequestBody BpmCategorySaveReqVO updateReqVO) {
        categoryService.updateCategory(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-sort-batch")
    @Operation(summary = "批量更新流程分类的排序")
    @Parameter(name = "ids", description = "分类编号列表", required = true, example = "1,2,3")
    @PreAuthorize("@ss.hasPermission('bpm:category:update')")
    public CommonResult<Boolean> updateCategorySortBatch(@RequestParam("ids") List<Long> ids) {
        categoryService.updateCategorySortBatch(ids);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除流程分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:category:delete')")
    public CommonResult<Boolean> deleteCategory(@RequestParam("id") Long id) {
        categoryService.deleteCategory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得流程分类", description = "支持 lang 或 Accept-Language 返回多语言 name")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @Parameter(name = "lang", description = "语言 zh/en/ja", example = "ja")
    @PreAuthorize("@ss.hasPermission('bpm:category:query')")
    public CommonResult<BpmCategoryRespVO> getCategory(
            @RequestParam("id") Long id,
            @RequestParam(value = "lang", required = false) String langParam,
            HttpServletRequest request) {
        BpmCategoryDO category = categoryService.getCategory(id);
        BpmCategoryRespVO vo = BeanUtils.toBean(category, BpmCategoryRespVO.class);
        String lang = StrUtil.isNotBlank(langParam) ? langParam : resolveLangFromRequest(request);
        if (StrUtil.isNotBlank(lang) && category.getNameI18n() != null) {
            vo.setName(BpmFormFieldI18nUtils.resolveMapByLang(category.getNameI18n(), lang, category.getName()));
        }
        return success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "获得流程分类分页", description = "支持 lang 或 Accept-Language 返回多语言 name")
    @Parameter(name = "lang", description = "语言 zh/en/ja", example = "ja")
    @PreAuthorize("@ss.hasPermission('bpm:category:query')")
    public CommonResult<PageResult<BpmCategoryRespVO>> getCategoryPage(
            @Valid BpmCategoryPageReqVO pageReqVO,
            @RequestParam(value = "lang", required = false) String langParam,
            HttpServletRequest request) {
        PageResult<BpmCategoryDO> pageResult = categoryService.getCategoryPage(pageReqVO);
        PageResult<BpmCategoryRespVO> voResult = BeanUtils.toBean(pageResult, BpmCategoryRespVO.class);
        String lang = StrUtil.isNotBlank(langParam) ? langParam : resolveLangFromRequest(request);
        if (StrUtil.isNotBlank(lang) && voResult.getList() != null) {
            for (int i = 0; i < voResult.getList().size(); i++) {
                BpmCategoryRespVO vo = voResult.getList().get(i);
                BpmCategoryDO cat = i < pageResult.getList().size() ? pageResult.getList().get(i) : null;
                if (cat != null && cat.getNameI18n() != null) {
                    vo.setName(BpmFormFieldI18nUtils.resolveMapByLang(cat.getNameI18n(), lang, cat.getName()));
                }
            }
        }
        return success(voResult);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获取流程分类的精简信息列表", description = "只包含被开启的分类；支持 lang 或 Accept-Language 返回多语言 name，供 App 等端展示")
    @Parameter(name = "lang", description = "语言 zh/en/ja", example = "ja")
    public CommonResult<List<BpmCategoryRespVO>> getCategorySimpleList(
            @RequestParam(value = "lang", required = false) String langParam,
            HttpServletRequest request) {
        List<BpmCategoryDO> list = categoryService.getCategoryListByStatus(CommonStatusEnum.ENABLE.getStatus());
        list.sort(Comparator.comparingInt(BpmCategoryDO::getSort));
        String lang = StrUtil.isNotBlank(langParam) ? langParam : resolveLangFromRequest(request);
        List<BpmCategoryRespVO> result = convertList(list, category -> {
            BpmCategoryRespVO vo = new BpmCategoryRespVO().setId(category.getId()).setCode(category.getCode());
            if (StrUtil.isNotBlank(lang) && category.getNameI18n() != null) {
                vo.setName(BpmFormFieldI18nUtils.resolveMapByLang(category.getNameI18n(), lang, category.getName()));
            } else {
                vo.setName(category.getName());
            }
            return vo;
        });
        return success(result);
    }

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