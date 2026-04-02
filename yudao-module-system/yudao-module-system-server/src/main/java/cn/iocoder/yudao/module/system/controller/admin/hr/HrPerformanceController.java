package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.service.hr.HrPerformanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 绩效管理")
@RestController
@RequestMapping("/system/hr-performance")
public class HrPerformanceController {

    @Resource
    private HrPerformanceService performanceService;

    // ===== 绩效方案 =====
    @PostMapping("/scheme/create")
    @Operation(summary = "创建绩效方案")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:create')")
    public CommonResult<Long> createScheme(@Valid @RequestBody HrPerformanceSchemeDO scheme) {
        return success(performanceService.createScheme(scheme, null));
    }

    @PutMapping("/scheme/update")
    @Operation(summary = "更新绩效方案")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:update')")
    public CommonResult<Boolean> updateScheme(@Valid @RequestBody HrPerformanceSchemeDO scheme) {
        performanceService.updateScheme(scheme, null);
        return success(true);
    }

    @DeleteMapping("/scheme/delete")
    @Operation(summary = "删除绩效方案")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:delete')")
    public CommonResult<Boolean> deleteScheme(@RequestParam("id") Long id) {
        performanceService.deleteScheme(id);
        return success(true);
    }

    @GetMapping("/scheme/get")
    @Operation(summary = "获得绩效方案")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:query')")
    public CommonResult<HrPerformanceSchemeDO> getScheme(@RequestParam("id") Long id) {
        return success(performanceService.getScheme(id));
    }

    @GetMapping("/scheme/page")
    @Operation(summary = "获得绩效方案分页")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:query')")
    public CommonResult<PageResult<HrPerformanceSchemeDO>> getSchemePage(PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "periodType", required = false) Integer periodType,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(performanceService.getSchemePage(pageParam, name, periodType, status));
    }

    @GetMapping("/indicator/list")
    @Operation(summary = "获得绩效方案的指标列表")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:query')")
    public CommonResult<List<HrPerformanceIndicatorDO>> getIndicatorList(@RequestParam("schemeId") Long schemeId) {
        return success(performanceService.getIndicatorsBySchemeId(schemeId));
    }

    // ===== 绩效评分 =====
    @PostMapping("/score/create")
    @Operation(summary = "创建绩效评分")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:create')")
    public CommonResult<Long> createScore(@Valid @RequestBody HrPerformanceScoreDO score) {
        return success(performanceService.createScore(score, null));
    }

    @PutMapping("/score/update")
    @Operation(summary = "更新绩效评分")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:update')")
    public CommonResult<Boolean> updateScore(@Valid @RequestBody HrPerformanceScoreDO score) {
        performanceService.updateScore(score, null);
        return success(true);
    }

    @DeleteMapping("/score/delete")
    @Operation(summary = "删除绩效评分")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:delete')")
    public CommonResult<Boolean> deleteScore(@RequestParam("id") Long id) {
        performanceService.deleteScore(id);
        return success(true);
    }

    @GetMapping("/score/get")
    @Operation(summary = "获得绩效评分")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:query')")
    public CommonResult<HrPerformanceScoreDO> getScore(@RequestParam("id") Long id) {
        return success(performanceService.getScore(id));
    }

    @GetMapping("/score/page")
    @Operation(summary = "获得绩效评分分页")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:query')")
    public CommonResult<PageResult<HrPerformanceScoreDO>> getScorePage(PageParam pageParam,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "periodValue", required = false) String periodValue,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(performanceService.getScorePage(pageParam, userId, periodValue, status));
    }

    @GetMapping("/score-item/list")
    @Operation(summary = "获得绩效评分明细列表")
    @PreAuthorize("@ss.hasPermission('system:hr-performance:query')")
    public CommonResult<List<HrPerformanceScoreItemDO>> getScoreItemList(@RequestParam("scoreId") Long scoreId) {
        return success(performanceService.getScoreItemsByScoreId(scoreId));
    }

}
