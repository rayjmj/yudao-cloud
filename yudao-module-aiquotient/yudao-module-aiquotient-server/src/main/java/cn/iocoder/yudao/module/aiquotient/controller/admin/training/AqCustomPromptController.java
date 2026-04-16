package cn.iocoder.yudao.module.aiquotient.controller.admin.training;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqCustomPromptPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqCustomPromptRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqCustomPromptSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqCustomPromptDO;
import cn.iocoder.yudao.module.aiquotient.service.training.AqCustomPromptService;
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

@Tag(name = "管理后台 - 智能问数自定义提示词")
@RestController
@RequestMapping("/aiquotient/custom-prompt")
@Validated
public class AqCustomPromptController {

    @Resource
    private AqCustomPromptService customPromptService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义提示词")
    @PreAuthorize("@ss.hasPermission('ai:aq-prompt:create')")
    public CommonResult<Long> createCustomPrompt(@Valid @RequestBody AqCustomPromptSaveReqVO createReqVO) {
        return success(customPromptService.createCustomPrompt(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义提示词")
    @PreAuthorize("@ss.hasPermission('ai:aq-prompt:update')")
    public CommonResult<Boolean> updateCustomPrompt(@Valid @RequestBody AqCustomPromptSaveReqVO updateReqVO) {
        customPromptService.updateCustomPrompt(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义提示词")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-prompt:delete')")
    public CommonResult<Boolean> deleteCustomPrompt(@RequestParam("id") Long id) {
        customPromptService.deleteCustomPrompt(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义提示词")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ai:aq-prompt:query')")
    public CommonResult<AqCustomPromptRespVO> getCustomPrompt(@RequestParam("id") Long id) {
        AqCustomPromptDO customPrompt = customPromptService.getCustomPrompt(id);
        return success(BeanUtils.toBean(customPrompt, AqCustomPromptRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义提示词分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-prompt:query')")
    public CommonResult<PageResult<AqCustomPromptRespVO>> getCustomPromptPage(@Valid AqCustomPromptPageReqVO pageReqVO) {
        PageResult<AqCustomPromptDO> pageResult = customPromptService.getCustomPromptPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AqCustomPromptRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得数据源的自定义提示词列表")
    @Parameter(name = "datasourceId", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-prompt:query')")
    public CommonResult<List<AqCustomPromptRespVO>> getCustomPromptListByDatasourceId(
            @RequestParam("datasourceId") Long datasourceId) {
        List<AqCustomPromptDO> list = customPromptService.getCustomPromptListByDatasourceId(datasourceId);
        return success(BeanUtils.toBean(list, AqCustomPromptRespVO.class));
    }

}
