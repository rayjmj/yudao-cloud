package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeFollowUpRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeFollowUpDO;
import cn.iocoder.yudao.module.system.service.hr.HrResumeFollowUpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 简历跟进记录")
@RestController
@RequestMapping("/system/hr-resume-follow-up")
public class HrResumeFollowUpController {

    @Resource
    private HrResumeFollowUpService followUpService;

    @PostMapping("/create")
    @Operation(summary = "创建跟进记录（备注）")
    @PreAuthorize("@ss.hasPermission('hr:resume:update')")
    public CommonResult<Long> createFollowUp(@RequestParam("resumeId") Long resumeId,
                                              @RequestParam("content") String content) {
        return success(followUpService.createFollowUp(resumeId, 0, content, null, null));
    }

    @GetMapping("/list-by-resume")
    @Operation(summary = "获得简历的跟进记录列表")
    @Parameter(name = "resumeId", description = "简历编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume:query')")
    public CommonResult<List<HrResumeFollowUpRespVO>> getFollowUpList(@RequestParam("resumeId") Long resumeId) {
        List<HrResumeFollowUpDO> list = followUpService.getFollowUpListByResumeId(resumeId);
        return success(BeanUtils.toBean(list, HrResumeFollowUpRespVO.class));
    }

}
