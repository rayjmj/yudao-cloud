package cn.iocoder.yudao.module.aiquotient.controller.admin.variable;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo.AqVariablePageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo.AqVariableRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo.AqVariableSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.variable.AqVariableDO;
import cn.iocoder.yudao.module.aiquotient.service.variable.AqVariableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 智能问数变量")
@RestController
@RequestMapping("/aiquotient/variable")
@Validated
public class AqVariableController {

    @Resource
    private AqVariableService variableService;

    @PostMapping("/create")
    @Operation(summary = "创建变量")
    @PreAuthorize("@ss.hasPermission('ai:aq-variable:create')")
    public CommonResult<Long> createVariable(@Valid @RequestBody AqVariableSaveReqVO createReqVO) {
        return success(variableService.createVariable(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新变量")
    @PreAuthorize("@ss.hasPermission('ai:aq-variable:update')")
    public CommonResult<Boolean> updateVariable(@Valid @RequestBody AqVariableSaveReqVO updateReqVO) {
        variableService.updateVariable(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除变量")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-variable:delete')")
    public CommonResult<Boolean> deleteVariable(@RequestParam("id") Long id) {
        variableService.deleteVariable(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得变量")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ai:aq-variable:query')")
    public CommonResult<AqVariableRespVO> getVariable(@RequestParam("id") Long id) {
        AqVariableDO variable = variableService.getVariable(id);
        return success(BeanUtils.toBean(variable, AqVariableRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得变量分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-variable:query')")
    public CommonResult<PageResult<AqVariableRespVO>> getVariablePage(@Valid AqVariablePageReqVO pageReqVO) {
        PageResult<AqVariableDO> pageResult = variableService.getVariablePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AqVariableRespVO.class));
    }

}
