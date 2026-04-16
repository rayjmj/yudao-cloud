package cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo.*;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard.AqDashboardDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard.AqDashboardWidgetDO;
import cn.iocoder.yudao.module.aiquotient.service.dashboard.AqDashboardService;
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

@Tag(name = "管理后台 - 智能问数仪表板")
@RestController
@RequestMapping("/aiquotient/dashboard")
@Validated
public class AqDashboardController {

    @Resource
    private AqDashboardService dashboardService;

    @PostMapping("/create")
    @Operation(summary = "创建仪表板")
    @PreAuthorize("@ss.hasPermission('ai:aq-dashboard:create')")
    public CommonResult<Long> createDashboard(@Valid @RequestBody AqDashboardSaveReqVO createReqVO) {
        return success(dashboardService.createDashboard(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新仪表板")
    @PreAuthorize("@ss.hasPermission('ai:aq-dashboard:update')")
    public CommonResult<Boolean> updateDashboard(@Valid @RequestBody AqDashboardSaveReqVO updateReqVO) {
        dashboardService.updateDashboard(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除仪表板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-dashboard:delete')")
    public CommonResult<Boolean> deleteDashboard(@RequestParam("id") Long id) {
        dashboardService.deleteDashboard(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得仪表板")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ai:aq-dashboard:query')")
    public CommonResult<AqDashboardRespVO> getDashboard(@RequestParam("id") Long id) {
        AqDashboardDO dashboard = dashboardService.getDashboard(id);
        return success(BeanUtils.toBean(dashboard, AqDashboardRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得仪表板分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-dashboard:query')")
    public CommonResult<PageResult<AqDashboardRespVO>> getDashboardPage(@Valid AqDashboardPageReqVO pageReqVO) {
        PageResult<AqDashboardDO> pageResult = dashboardService.getDashboardPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AqDashboardRespVO.class));
    }

    @PostMapping("/widget/save-list")
    @Operation(summary = "批量保存仪表板组件")
    @Parameter(name = "dashboardId", description = "仪表板编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-dashboard:update')")
    public CommonResult<Boolean> saveWidgetList(@RequestParam("dashboardId") Long dashboardId,
                                                @Valid @RequestBody List<AqDashboardWidgetSaveReqVO> widgets) {
        dashboardService.saveWidgetList(dashboardId, widgets);
        return success(true);
    }

    @GetMapping("/widget/list")
    @Operation(summary = "获得仪表板组件列表")
    @Parameter(name = "dashboardId", description = "仪表板编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-dashboard:query')")
    public CommonResult<List<AqDashboardWidgetSaveReqVO>> getWidgetList(@RequestParam("dashboardId") Long dashboardId) {
        List<AqDashboardWidgetDO> widgets = dashboardService.getWidgetListByDashboardId(dashboardId);
        return success(BeanUtils.toBean(widgets, AqDashboardWidgetSaveReqVO.class));
    }

}
