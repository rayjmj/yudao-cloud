package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeUpdateStatusReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeDO;
import cn.iocoder.yudao.module.system.service.hr.HrResumeParseService;
import cn.iocoder.yudao.module.system.service.hr.HrResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 简历管理")
@RestController
@RequestMapping("/system/hr-resume")
public class HrResumeController {

    @Resource
    private HrResumeService resumeService;

    @Resource
    private HrResumeParseService resumeParseService;

    @PostMapping("/create")
    @Operation(summary = "创建简历")
    @PreAuthorize("@ss.hasPermission('hr:resume:create')")
    public CommonResult<Long> createResume(@Valid @RequestBody HrResumeSaveReqVO createReqVO) {
        return success(resumeService.createResume(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新简历")
    @PreAuthorize("@ss.hasPermission('hr:resume:update')")
    public CommonResult<Boolean> updateResume(@Valid @RequestBody HrResumeSaveReqVO updateReqVO) {
        resumeService.updateResume(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除简历")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume:delete')")
    public CommonResult<Boolean> deleteResume(@RequestParam("id") Long id) {
        resumeService.deleteResume(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得简历详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume:query')")
    public CommonResult<HrResumeRespVO> getResume(@RequestParam("id") Long id) {
        return success(resumeService.getResumeDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得简历分页")
    @PreAuthorize("@ss.hasPermission('hr:resume:query')")
    public CommonResult<PageResult<HrResumeRespVO>> getResumePage(PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "source", required = false) Integer source,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "highestEducation", required = false) Integer highestEducation,
            @RequestParam(value = "talentPoolId", required = false) Long talentPoolId) {
        PageResult<HrResumeDO> pageResult = resumeService.getResumePage(pageParam, name, phone,
                source, status, highestEducation, talentPoolId);
        return success(BeanUtils.toBean(pageResult, HrResumeRespVO.class));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新简历状态")
    @PreAuthorize("@ss.hasPermission('hr:resume:update-status')")
    public CommonResult<Boolean> updateResumeStatus(@Valid @RequestBody HrResumeUpdateStatusReqVO reqVO) {
        resumeService.updateResumeStatus(reqVO);
        return success(true);
    }

    @PutMapping("/move-to-talent-pool")
    @Operation(summary = "移入人才库")
    @PreAuthorize("@ss.hasPermission('hr:resume:update-status')")
    public CommonResult<Boolean> moveToTalentPool(@RequestParam("id") Long id,
                                                   @RequestParam(value = "talentPoolId", required = false) Long talentPoolId) {
        resumeService.moveToTalentPool(id, talentPoolId);
        return success(true);
    }

    @PutMapping("/activate")
    @Operation(summary = "从人才库激活简历")
    @Parameter(name = "id", description = "简历编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume:update')")
    public CommonResult<Boolean> activateResume(@RequestParam("id") Long id) {
        resumeService.activateResume(id);
        return success(true);
    }

    @PutMapping("/batch-tag")
    @Operation(summary = "批量设置标签")
    @PreAuthorize("@ss.hasPermission('hr:resume:update')")
    public CommonResult<Boolean> batchTag(@RequestParam("resumeIds") List<Long> resumeIds,
                                           @RequestParam("tagIds") List<Long> tagIds) {
        resumeService.batchTag(resumeIds, tagIds);
        return success(true);
    }

    @GetMapping("/check-duplicate")
    @Operation(summary = "检查手机号是否重复")
    @PreAuthorize("@ss.hasPermission('hr:resume:query')")
    public CommonResult<Boolean> checkDuplicate(@RequestParam("phone") String phone,
                                                 @RequestParam(value = "excludeId", required = false) Long excludeId) {
        return success(resumeService.checkDuplicate(phone, excludeId));
    }

    @PostMapping("/parse-file")
    @Operation(summary = "AI解析简历文件")
    @PreAuthorize("@ss.hasPermission('hr:resume:create')")
    public CommonResult<HrResumeSaveReqVO> parseResumeFile(@RequestParam("file") MultipartFile file) {
        return success(resumeParseService.parseResumeFile(file));
    }

}
