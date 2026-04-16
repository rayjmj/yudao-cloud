package cn.iocoder.yudao.module.aiquotient.controller.admin.training;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTerminologyPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTerminologyRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTerminologySaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTerminologyDO;
import cn.iocoder.yudao.module.aiquotient.service.training.AqTerminologyService;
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

@Tag(name = "管理后台 - 智能问数业务术语")
@RestController
@RequestMapping("/aiquotient/terminology")
@Validated
public class AqTerminologyController {

    @Resource
    private AqTerminologyService terminologyService;

    @PostMapping("/create")
    @Operation(summary = "创建业务术语")
    @PreAuthorize("@ss.hasPermission('ai:aq-terminology:create')")
    public CommonResult<Long> createTerminology(@Valid @RequestBody AqTerminologySaveReqVO createReqVO) {
        return success(terminologyService.createTerminology(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新业务术语")
    @PreAuthorize("@ss.hasPermission('ai:aq-terminology:update')")
    public CommonResult<Boolean> updateTerminology(@Valid @RequestBody AqTerminologySaveReqVO updateReqVO) {
        terminologyService.updateTerminology(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除业务术语")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-terminology:delete')")
    public CommonResult<Boolean> deleteTerminology(@RequestParam("id") Long id) {
        terminologyService.deleteTerminology(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得业务术语")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ai:aq-terminology:query')")
    public CommonResult<AqTerminologyRespVO> getTerminology(@RequestParam("id") Long id) {
        AqTerminologyDO terminology = terminologyService.getTerminology(id);
        return success(BeanUtils.toBean(terminology, AqTerminologyRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得业务术语分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-terminology:query')")
    public CommonResult<PageResult<AqTerminologyRespVO>> getTerminologyPage(@Valid AqTerminologyPageReqVO pageReqVO) {
        PageResult<AqTerminologyDO> pageResult = terminologyService.getTerminologyPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AqTerminologyRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得业务术语列表")
    @Parameter(name = "datasourceId", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-terminology:query')")
    public CommonResult<List<AqTerminologyRespVO>> getTerminologyList(@RequestParam("datasourceId") Long datasourceId) {
        List<AqTerminologyDO> list = terminologyService.getTerminologyListByDatasourceId(datasourceId);
        return success(BeanUtils.toBean(list, AqTerminologyRespVO.class));
    }

}
