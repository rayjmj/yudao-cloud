package cn.iocoder.yudao.module.aiquotient.controller.admin.view;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.view.AqViewDO;
import cn.iocoder.yudao.module.aiquotient.service.view.AqViewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 智能问数虚拟视图")
@RestController
@RequestMapping("/aiquotient/view")
@Validated
public class AqViewController {

    @Resource
    private AqViewService viewService;

    @PostMapping("/create")
    @Operation(summary = "创建虚拟视图")
    @PreAuthorize("@ss.hasPermission('ai:aq-view:create')")
    public CommonResult<Long> createView(@RequestBody AqViewDO viewDO) {
        return success(viewService.createView(viewDO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新虚拟视图")
    @PreAuthorize("@ss.hasPermission('ai:aq-view:update')")
    public CommonResult<Boolean> updateView(@RequestBody AqViewDO viewDO) {
        viewService.updateView(viewDO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除虚拟视图")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-view:delete')")
    public CommonResult<Boolean> deleteView(@RequestParam("id") Long id) {
        viewService.deleteView(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得虚拟视图")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-view:query')")
    public CommonResult<AqViewDO> getView(@RequestParam("id") Long id) {
        return success(viewService.getView(id));
    }

    @GetMapping("/list")
    @Operation(summary = "获得虚拟视图列表")
    @Parameter(name = "datasourceId", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-view:query')")
    public CommonResult<List<AqViewDO>> getViewList(@RequestParam("datasourceId") Long datasourceId) {
        return success(viewService.getViewListByDatasourceId(datasourceId));
    }

}
