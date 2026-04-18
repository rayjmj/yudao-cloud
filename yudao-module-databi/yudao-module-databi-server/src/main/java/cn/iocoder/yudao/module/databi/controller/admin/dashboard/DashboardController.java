package cn.iocoder.yudao.module.databi.controller.admin.dashboard;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.dashboard.vo.*;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardWidgetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.mobile.MobileLayoutDO;
import cn.iocoder.yudao.module.databi.service.dashboard.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 仪表盘")
@RestController
@RequestMapping("/databi/dashboard")
@Validated
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    @PostMapping("/create")
    @Operation(summary = "创建仪表盘")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:create')")
    public CommonResult<Long> createDashboard(@Valid @RequestBody DashboardSaveReqVO createReqVO) {
        return success(dashboardService.createDashboard(BeanUtils.toBean(createReqVO, DashboardDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新仪表盘")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:update')")
    public CommonResult<Boolean> updateDashboard(@Valid @RequestBody DashboardSaveReqVO updateReqVO) {
        dashboardService.updateDashboard(BeanUtils.toBean(updateReqVO, DashboardDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除仪表盘")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:delete')")
    public CommonResult<Boolean> deleteDashboard(@RequestParam("id") Long id) {
        dashboardService.deleteDashboard(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得仪表盘")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:query')")
    public CommonResult<DashboardRespVO> getDashboard(@RequestParam("id") Long id) {
        DashboardDO dashboard = dashboardService.getDashboard(id);
        return success(BeanUtils.toBean(dashboard, DashboardRespVO.class));
    }

    @GetMapping("/detail")
    @Operation(summary = "获得仪表盘详情（含组件）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:query')")
    public CommonResult<Map<String, Object>> getDashboardDetail(@RequestParam("id") Long id) {
        return success(dashboardService.getDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得仪表盘分页")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:query')")
    public CommonResult<PageResult<DashboardRespVO>> getDashboardPage(@Valid DashboardPageReqVO pageReqVO) {
        PageResult<DashboardDO> pageResult = dashboardService.getDashboardPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DashboardRespVO.class));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布仪表盘")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:update')")
    public CommonResult<Boolean> publish(@RequestParam("id") Long id) {
        dashboardService.publish(id, true);
        return success(true);
    }

    @PostMapping("/revert")
    @Operation(summary = "撤销发布仪表盘")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:update')")
    public CommonResult<Boolean> revert(@RequestParam("id") Long id) {
        dashboardService.revert(id);
        return success(true);
    }

    @PostMapping("/widget/save-batch")
    @Operation(summary = "批量保存仪表盘组件")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:update')")
    public CommonResult<Boolean> saveWidgetsBatch(@RequestParam("dashboardId") Long dashboardId,
                                                  @Valid @RequestBody List<DashboardWidgetSaveReqVO> widgets) {
        dashboardService.saveWidgetsBatch(dashboardId, BeanUtils.toBean(widgets, DashboardWidgetDO.class));
        return success(true);
    }

    @GetMapping("/widget/list")
    @Operation(summary = "获得仪表盘组件列表")
    @Parameter(name = "dashboardId", description = "仪表盘编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:query')")
    public CommonResult<List<DashboardWidgetDO>> getWidgetList(@RequestParam("dashboardId") Long dashboardId) {
        return success(dashboardService.getWidgets(dashboardId));
    }

    @GetMapping("/mobile-layout")
    @Operation(summary = "获得移动端布局")
    @Parameter(name = "dashboardId", description = "仪表盘编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:query')")
    public CommonResult<MobileLayoutDO> getMobileLayout(@RequestParam("dashboardId") Long dashboardId) {
        return success(dashboardService.getMobileLayout(dashboardId));
    }

    @PutMapping("/mobile-layout")
    @Operation(summary = "保存移动端布局")
    @PreAuthorize("@ss.hasPermission('databi:dashboard:update')")
    public CommonResult<Boolean> saveMobileLayout(@Valid @RequestBody MobileLayoutSaveReqVO reqVO) {
        dashboardService.saveMobileLayout(BeanUtils.toBean(reqVO, MobileLayoutDO.class));
        return success(true);
    }

}
