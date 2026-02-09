package cn.iocoder.yudao.module.bpm.controller.admin.report;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportCreateReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportPageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportRespVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportReceiverDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import cn.iocoder.yudao.module.bpm.service.report.BpmReportService;
import cn.iocoder.yudao.module.bpm.service.report.BpmReportTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 汇报管理")
@RestController
@RequestMapping("/bpm/report")
@Validated
public class BpmReportController {

    @Resource
    private BpmReportService reportService;

    @Resource
    private BpmReportTemplateService reportTemplateService;

    @PostMapping("/create")
    @Operation(summary = "提交/保存汇报")
    public CommonResult<Long> createReport(@Valid @RequestBody BpmReportCreateReqVO createReqVO) {
        return success(reportService.createOrUpdateReport(getLoginUserId(), createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新汇报草稿")
    public CommonResult<Long> updateReport(@Valid @RequestBody BpmReportCreateReqVO updateReqVO) {
        return success(reportService.createOrUpdateReport(getLoginUserId(), updateReqVO));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除汇报")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<Boolean> deleteReport(@RequestParam("id") Long id) {
        reportService.deleteReport(getLoginUserId(), id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得汇报详情")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<BpmReportRespVO> getReport(@RequestParam("id") Long id) {
        BpmReportDO report = reportService.getReport(id);
        if (report == null) {
            return success(null);
        }
        BpmReportRespVO respVO = BeanUtils.toBean(report, BpmReportRespVO.class);

        // 填充模板信息
        BpmReportTemplateDO template = reportTemplateService.getTemplate(report.getTemplateId());
        if (template != null) {
            respVO.setTemplateName(template.getName());
            respVO.setTemplateType(template.getType());
        }

        // 填充接收人信息
        List<BpmReportReceiverDO> receivers = reportService.getReportReceivers(id);
        respVO.setReceivers(receivers.stream().map(r -> {
            BpmReportRespVO.ReceiverVO rv = new BpmReportRespVO.ReceiverVO();
            rv.setUserId(r.getUserId());
            rv.setReadStatus(r.getReadStatus());
            rv.setReadTime(r.getReadTime());
            return rv;
        }).collect(Collectors.toList()));

        // 自动标记已读
        reportService.readReport(getLoginUserId(), id);

        return success(respVO);
    }

    @GetMapping("/page-my")
    @Operation(summary = "我提交的汇报分页")
    public CommonResult<PageResult<BpmReportRespVO>> getMyReportPage(@Valid BpmReportPageReqVO pageReqVO) {
        PageResult<BpmReportDO> pageResult = reportService.getMyReportPage(getLoginUserId(), pageReqVO);
        return success(BeanUtils.toBean(pageResult, BpmReportRespVO.class));
    }

    @GetMapping("/page-received")
    @Operation(summary = "我收到的汇报分页")
    public CommonResult<PageResult<BpmReportRespVO>> getReceivedReportPage(@Valid BpmReportPageReqVO pageReqVO) {
        PageResult<BpmReportDO> pageResult = reportService.getReceivedReportPage(getLoginUserId(), pageReqVO);
        return success(BeanUtils.toBean(pageResult, BpmReportRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "所有汇报分页（管理端）")
    @PreAuthorize("@ss.hasPermission('bpm:report:query')")
    public CommonResult<PageResult<BpmReportRespVO>> getReportPage(@Valid BpmReportPageReqVO pageReqVO) {
        PageResult<BpmReportDO> pageResult = reportService.getReportPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, BpmReportRespVO.class));
    }

    @PutMapping("/read")
    @Operation(summary = "标记汇报已读")
    @Parameter(name = "id", description = "汇报编号", required = true)
    public CommonResult<Boolean> readReport(@RequestParam("id") Long id) {
        reportService.readReport(getLoginUserId(), id);
        return success(true);
    }

}
