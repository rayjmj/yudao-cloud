package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.service.hr.HrRecruitmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 招聘管理")
@RestController
@RequestMapping("/system/hr-recruitment")
@Validated
public class HrRecruitmentController {
    @Resource
    private HrRecruitmentService recruitmentService;

    @PostMapping("/demand/create")
    @Operation(summary = "创建招聘需求")
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:create')")
    public CommonResult<Long> createDemand(@Valid @RequestBody HrRecruitmentDemandSaveReqVO vo) {
        return success(recruitmentService.createDemand(BeanUtils.toBean(vo, HrRecruitmentDemandDO.class)));
    }

    @PutMapping("/demand/update")
    @Operation(summary = "更新招聘需求")
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:update')")
    public CommonResult<Boolean> updateDemand(@Valid @RequestBody HrRecruitmentDemandSaveReqVO vo) {
        recruitmentService.updateDemand(BeanUtils.toBean(vo, HrRecruitmentDemandDO.class));
        return success(true);
    }

    @DeleteMapping("/demand/delete")
    @Operation(summary = "删除招聘需求")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:delete')")
    public CommonResult<Boolean> deleteDemand(@RequestParam("id") Long id) {
        recruitmentService.deleteDemand(id);
        return success(true);
    }

    @GetMapping("/demand/get")
    @Operation(summary = "获得招聘需求")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:query')")
    public CommonResult<HrRecruitmentDemandRespVO> getDemand(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(recruitmentService.getDemand(id), HrRecruitmentDemandRespVO.class));
    }

    @GetMapping("/demand/page")
    @Operation(summary = "获得招聘需求分页")
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:query')")
    public CommonResult<PageResult<HrRecruitmentDemandRespVO>> getDemandPage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "positionName", required = false) String positionName,
            @RequestParam(value = "deptId", required = false) Long deptId,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<HrRecruitmentDemandDO> pageResult = recruitmentService.getDemandPage(pageNo, pageSize, positionName, deptId, status);
        return success(BeanUtils.toBean(pageResult, HrRecruitmentDemandRespVO.class));
    }

    @PutMapping("/demand/submit")
    @Operation(summary = "提交招聘需求送审")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:update')")
    public CommonResult<Boolean> submitDemand(@RequestParam("id") Long id) {
        recruitmentService.submitDemand(id);
        return success(true);
    }

    @PostMapping("/candidate/create")
    @Operation(summary = "创建候选人")
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:create')")
    public CommonResult<Long> createCandidate(@Valid @RequestBody HrCandidateSaveReqVO vo) {
        return success(recruitmentService.createCandidate(BeanUtils.toBean(vo, HrCandidateDO.class)));
    }

    @PutMapping("/candidate/update")
    @Operation(summary = "更新候选人")
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:update')")
    public CommonResult<Boolean> updateCandidate(@Valid @RequestBody HrCandidateSaveReqVO vo) {
        recruitmentService.updateCandidate(BeanUtils.toBean(vo, HrCandidateDO.class));
        return success(true);
    }

    @DeleteMapping("/candidate/delete")
    @Operation(summary = "删除候选人")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:delete')")
    public CommonResult<Boolean> deleteCandidate(@RequestParam("id") Long id) {
        recruitmentService.deleteCandidate(id);
        return success(true);
    }

    @GetMapping("/candidate/get")
    @Operation(summary = "获得候选人")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:query')")
    public CommonResult<HrCandidateRespVO> getCandidate(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(recruitmentService.getCandidate(id), HrCandidateRespVO.class));
    }

    @GetMapping("/candidate/page")
    @Operation(summary = "获得候选人分页")
    @PreAuthorize("@ss.hasPermission('system:hr-recruitment:query')")
    public CommonResult<PageResult<HrCandidateRespVO>> getCandidatePage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "demandId", required = false) Long demandId,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<HrCandidateDO> pageResult = recruitmentService.getCandidatePage(pageNo, pageSize, name, demandId, status);
        return success(BeanUtils.toBean(pageResult, HrCandidateRespVO.class));
    }
}
