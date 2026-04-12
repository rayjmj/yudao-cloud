package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrInterviewRecordRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrInterviewRecordSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrInterviewRecordDO;
import cn.iocoder.yudao.module.system.service.hr.HrInterviewRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 面试记录")
@RestController
@RequestMapping("/system/hr-interview")
public class HrInterviewRecordController {

    @Resource
    private HrInterviewRecordService interviewRecordService;

    @PostMapping("/create")
    @Operation(summary = "创建面试记录")
    @PreAuthorize("@ss.hasPermission('hr:interview:create')")
    public CommonResult<Long> createInterviewRecord(@Valid @RequestBody HrInterviewRecordSaveReqVO createReqVO) {
        return success(interviewRecordService.createInterviewRecord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新面试记录")
    @PreAuthorize("@ss.hasPermission('hr:interview:update')")
    public CommonResult<Boolean> updateInterviewRecord(@Valid @RequestBody HrInterviewRecordSaveReqVO updateReqVO) {
        interviewRecordService.updateInterviewRecord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除面试记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:interview:delete')")
    public CommonResult<Boolean> deleteInterviewRecord(@RequestParam("id") Long id) {
        interviewRecordService.deleteInterviewRecord(id);
        return success(true);
    }

    @GetMapping("/list-by-resume")
    @Operation(summary = "获得简历的面试记录列表")
    @Parameter(name = "resumeId", description = "简历编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume:query')")
    public CommonResult<List<HrInterviewRecordRespVO>> getInterviewRecordList(
            @RequestParam("resumeId") Long resumeId) {
        List<HrInterviewRecordDO> list = interviewRecordService.getInterviewRecordListByResumeId(resumeId);
        return success(BeanUtils.toBean(list, HrInterviewRecordRespVO.class));
    }

}
