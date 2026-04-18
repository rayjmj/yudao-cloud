package cn.iocoder.yudao.module.databi.controller.admin.report;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.report.vo.ReportSchedulePageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.report.vo.ReportScheduleRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.report.vo.ReportScheduleSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.report.ReportScheduleDO;
import cn.iocoder.yudao.module.databi.service.report.ReportScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 报表调度")
@RestController
@RequestMapping("/databi/report")
@Validated
public class ReportScheduleController {

    @Resource
    private ReportScheduleService reportScheduleService;

    @PostMapping("/create")
    @Operation(summary = "创建报表调度")
    @PreAuthorize("@ss.hasPermission('databi:report:create')")
    public CommonResult<Long> createReportSchedule(@Valid @RequestBody ReportScheduleSaveReqVO createReqVO) {
        return success(reportScheduleService.createReportSchedule(BeanUtils.toBean(createReqVO, ReportScheduleDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新报表调度")
    @PreAuthorize("@ss.hasPermission('databi:report:update')")
    public CommonResult<Boolean> updateReportSchedule(@Valid @RequestBody ReportScheduleSaveReqVO updateReqVO) {
        reportScheduleService.updateReportSchedule(BeanUtils.toBean(updateReqVO, ReportScheduleDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除报表调度")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:report:delete')")
    public CommonResult<Boolean> deleteReportSchedule(@RequestParam("id") Long id) {
        reportScheduleService.deleteReportSchedule(id);
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获得报表调度分页")
    @PreAuthorize("@ss.hasPermission('databi:report:query')")
    public CommonResult<PageResult<ReportScheduleRespVO>> getReportSchedulePage(@Valid ReportSchedulePageReqVO pageReqVO) {
        PageResult<ReportScheduleDO> pageResult = reportScheduleService.getReportSchedulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ReportScheduleRespVO.class));
    }

    @PostMapping("/send")
    @Operation(summary = "立即发送报表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:report:update')")
    public CommonResult<Boolean> sendNow(@RequestParam("id") Long id) {
        reportScheduleService.sendNow(id);
        return success(true);
    }

}
