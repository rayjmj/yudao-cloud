package cn.iocoder.yudao.module.report.controller.admin.lreport;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareCreateReqVO;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareRespVO;
import cn.iocoder.yudao.module.report.service.lreport.LreportShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - LuckReport 报表分享")
@RestController
@RequestMapping("/report/lreport/template")
@Validated
@Slf4j
public class LreportShareController {

    @Resource
    private LreportShareService shareService;

    @PostMapping("/{templateId}/shares")
    @Operation(summary = "创建分享链接")
    @Parameter(name = "templateId", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<LreportShareRespVO> createShare(
            @PathVariable Long templateId,
            @Valid @RequestBody LreportShareCreateReqVO reqVO) {
        return success(shareService.createShare(templateId, reqVO));
    }

    @GetMapping("/{templateId}/shares")
    @Operation(summary = "查询报表的所有分享链接")
    @Parameter(name = "templateId", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<List<LreportShareRespVO>> getShareList(@PathVariable Long templateId) {
        return success(shareService.getShareList(templateId));
    }

    @DeleteMapping("/shares/{shareId}")
    @Operation(summary = "删除分享链接")
    @Parameter(name = "shareId", description = "分享ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> deleteShare(@PathVariable Long shareId) {
        shareService.deleteShare(shareId);
        return success(true);
    }
}
