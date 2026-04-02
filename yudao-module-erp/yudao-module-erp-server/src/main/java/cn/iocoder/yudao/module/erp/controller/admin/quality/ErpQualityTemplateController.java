package cn.iocoder.yudao.module.erp.controller.admin.quality;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.*;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityTemplateDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityTemplateItemDO;
import cn.iocoder.yudao.module.erp.service.quality.ErpQualityTemplateService;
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

@Tag(name = "管理后台 - ERP 检验模板")
@RestController
@RequestMapping("/erp/quality-template")
@Validated
public class ErpQualityTemplateController {

    @Resource
    private ErpQualityTemplateService templateService;

    @PostMapping("/create")
    @Operation(summary = "创建检验模板")
    @PreAuthorize("@ss.hasPermission('erp:quality-template:create')")
    public CommonResult<Long> createTemplate(@Valid @RequestBody ErpQualityTemplateSaveReqVO createReqVO) {
        return success(templateService.createTemplate(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新检验模板")
    @PreAuthorize("@ss.hasPermission('erp:quality-template:update')")
    public CommonResult<Boolean> updateTemplate(@Valid @RequestBody ErpQualityTemplateSaveReqVO updateReqVO) {
        templateService.updateTemplate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除检验模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:quality-template:delete')")
    public CommonResult<Boolean> deleteTemplate(@RequestParam("id") Long id) {
        templateService.deleteTemplate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得检验模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:quality-template:query')")
    public CommonResult<ErpQualityTemplateRespVO> getTemplate(@RequestParam("id") Long id) {
        ErpQualityTemplateDO template = templateService.getTemplate(id);
        ErpQualityTemplateRespVO respVO = BeanUtils.toBean(template, ErpQualityTemplateRespVO.class);
        if (respVO != null) {
            List<ErpQualityTemplateItemDO> items = templateService.getTemplateItemsByTemplateId(id);
            respVO.setItems(BeanUtils.toBean(items, ErpQualityTemplateRespVO.Item.class));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得检验模板分页")
    @PreAuthorize("@ss.hasPermission('erp:quality-template:query')")
    public CommonResult<PageResult<ErpQualityTemplateRespVO>> getTemplatePage(@Valid ErpQualityTemplatePageReqVO pageReqVO) {
        PageResult<ErpQualityTemplateDO> pageResult = templateService.getTemplatePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpQualityTemplateRespVO.class));
    }

}
