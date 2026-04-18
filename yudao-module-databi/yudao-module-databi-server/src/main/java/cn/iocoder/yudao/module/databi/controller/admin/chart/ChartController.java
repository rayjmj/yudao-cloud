package cn.iocoder.yudao.module.databi.controller.admin.chart;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.chart.vo.ChartPageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.chart.vo.ChartRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.chart.vo.ChartSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.chart.ChartDO;
import cn.iocoder.yudao.module.databi.service.chart.ChartService;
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

@Tag(name = "管理后台 - DataBI 图表")
@RestController
@RequestMapping("/databi/chart")
@Validated
public class ChartController {

    @Resource
    private ChartService chartService;

    @PostMapping("/create")
    @Operation(summary = "创建图表")
    @PreAuthorize("@ss.hasPermission('databi:chart:create')")
    public CommonResult<Long> createChart(@Valid @RequestBody ChartSaveReqVO createReqVO) {
        return success(chartService.createChart(BeanUtils.toBean(createReqVO, ChartDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新图表")
    @PreAuthorize("@ss.hasPermission('databi:chart:update')")
    public CommonResult<Boolean> updateChart(@Valid @RequestBody ChartSaveReqVO updateReqVO) {
        chartService.updateChart(BeanUtils.toBean(updateReqVO, ChartDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除图表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:chart:delete')")
    public CommonResult<Boolean> deleteChart(@RequestParam("id") Long id) {
        chartService.deleteChart(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得图表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:chart:query')")
    public CommonResult<ChartRespVO> getChart(@RequestParam("id") Long id) {
        ChartDO chart = chartService.getChart(id);
        return success(BeanUtils.toBean(chart, ChartRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得图表分页")
    @PreAuthorize("@ss.hasPermission('databi:chart:query')")
    public CommonResult<PageResult<ChartRespVO>> getChartPage(@Valid ChartPageReqVO pageReqVO) {
        PageResult<ChartDO> pageResult = chartService.getChartPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ChartRespVO.class));
    }

    @PostMapping("/data")
    @Operation(summary = "查询图表数据")
    @PreAuthorize("@ss.hasPermission('databi:chart:query')")
    public CommonResult<Map<String, Object>> queryData(@RequestParam("id") Long id,
                                                       @RequestBody(required = false) Map<String, Object> runtimeFilters) {
        return success(chartService.queryData(id, runtimeFilters));
    }

    @PostMapping("/data/preview")
    @Operation(summary = "预览图表数据（未保存的图表）")
    @PreAuthorize("@ss.hasPermission('databi:chart:query')")
    public CommonResult<Map<String, Object>> previewData(@Valid @RequestBody ChartSaveReqVO chartVO) {
        ChartDO chart = BeanUtils.toBean(chartVO, ChartDO.class);
        return success(chartService.previewData(chart, null));
    }

    @GetMapping("/types")
    @Operation(summary = "获得支持的图表类型列表")
    @PreAuthorize("@ss.hasPermission('databi:chart:query')")
    public CommonResult<List<String>> getChartTypes() {
        return success(chartService.getChartTypes());
    }

}
