package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrOnboardingRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrOnboardingSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.DeptDO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.PostDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrOnboardingDO;
import cn.iocoder.yudao.module.system.service.dept.DeptService;
import cn.iocoder.yudao.module.system.service.dept.PostService;
import cn.iocoder.yudao.module.system.service.hr.HrOnboardingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 入职审批")
@RestController
@RequestMapping("/system/hr-onboarding")
public class HrOnboardingController {

    @Resource
    private HrOnboardingService onboardingService;
    @Resource
    private DeptService deptService;
    @Resource
    private PostService postService;

    @PostMapping("/create")
    @Operation(summary = "创建入职审批")
    @PreAuthorize("@ss.hasPermission('hr:onboarding:create')")
    public CommonResult<Long> createOnboarding(@Valid @RequestBody HrOnboardingSaveReqVO createReqVO) {
        return success(onboardingService.createOnboarding(createReqVO));
    }

    @PutMapping("/submit")
    @Operation(summary = "提交入职审批")
    @Parameter(name = "id", description = "入职审批编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:onboarding:submit')")
    public CommonResult<Boolean> submitOnboarding(@RequestParam("id") Long id) {
        onboardingService.submitOnboarding(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得入职审批详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:onboarding:query')")
    public CommonResult<HrOnboardingRespVO> getOnboarding(@RequestParam("id") Long id) {
        HrOnboardingDO onboarding = onboardingService.getOnboarding(id);
        HrOnboardingRespVO respVO = BeanUtils.toBean(onboarding, HrOnboardingRespVO.class);
        fillDeptAndPostName(respVO);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得入职审批分页")
    @PreAuthorize("@ss.hasPermission('hr:onboarding:query')")
    public CommonResult<PageResult<HrOnboardingRespVO>> getOnboardingPage(PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<HrOnboardingDO> pageResult = onboardingService.getOnboardingPage(pageParam, name, status);
        PageResult<HrOnboardingRespVO> voPageResult = BeanUtils.toBean(pageResult, HrOnboardingRespVO.class);
        // 填充部门名称和岗位名称
        if (voPageResult.getList() != null) {
            voPageResult.getList().forEach(this::fillDeptAndPostName);
        }
        return success(voPageResult);
    }

    @PutMapping("/approve")
    @Operation(summary = "审批通过")
    @Parameter(name = "id", description = "入职审批编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:onboarding:approve')")
    public CommonResult<Boolean> approveOnboarding(@RequestParam("id") Long id) {
        onboardingService.approveOnboarding(id);
        return success(true);
    }

    @PutMapping("/reject")
    @Operation(summary = "审批驳回")
    @PreAuthorize("@ss.hasPermission('hr:onboarding:approve')")
    public CommonResult<Boolean> rejectOnboarding(@RequestParam("id") Long id,
            @RequestParam(value = "reason", required = false) String reason) {
        onboardingService.rejectOnboarding(id, reason);
        return success(true);
    }

    /**
     * 填充部门名称和岗位名称
     */
    private void fillDeptAndPostName(HrOnboardingRespVO vo) {
        if (vo == null) {
            return;
        }
        if (vo.getDeptId() != null) {
            DeptDO dept = deptService.getDept(vo.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getName());
            }
        }
        if (vo.getPostId() != null) {
            PostDO post = postService.getPost(vo.getPostId());
            if (post != null) {
                vo.setPostName(post.getName());
            }
        }
    }

}
