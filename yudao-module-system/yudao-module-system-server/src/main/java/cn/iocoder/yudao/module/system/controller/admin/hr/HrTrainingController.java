package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.service.hr.HrTrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 培训管理")
@RestController
@RequestMapping("/system/hr-training")
@Validated
public class HrTrainingController {
    @Resource
    private HrTrainingService trainingService;

    @PostMapping("/plan/create")
    @Operation(summary = "创建培训计划")
    @PreAuthorize("@ss.hasPermission('system:hr-training:create')")
    public CommonResult<Long> createPlan(@Valid @RequestBody HrTrainingPlanSaveReqVO vo) {
        return success(trainingService.createPlan(BeanUtils.toBean(vo, HrTrainingPlanDO.class), null));
    }

    @PutMapping("/plan/update")
    @Operation(summary = "更新培训计划")
    @PreAuthorize("@ss.hasPermission('system:hr-training:update')")
    public CommonResult<Boolean> updatePlan(@Valid @RequestBody HrTrainingPlanSaveReqVO vo) {
        trainingService.updatePlan(BeanUtils.toBean(vo, HrTrainingPlanDO.class), null);
        return success(true);
    }

    @DeleteMapping("/plan/delete")
    @Operation(summary = "删除培训计划")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-training:delete')")
    public CommonResult<Boolean> deletePlan(@RequestParam("id") Long id) {
        trainingService.deletePlan(id);
        return success(true);
    }

    @GetMapping("/plan/get")
    @Operation(summary = "获得培训计划")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-training:query')")
    public CommonResult<HrTrainingPlanRespVO> getPlan(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(trainingService.getPlan(id), HrTrainingPlanRespVO.class));
    }

    @GetMapping("/plan/page")
    @Operation(summary = "获得培训计划分页")
    @PreAuthorize("@ss.hasPermission('system:hr-training:query')")
    public CommonResult<PageResult<HrTrainingPlanRespVO>> getPlanPage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<HrTrainingPlanDO> pageResult = trainingService.getPlanPage(pageNo, pageSize, name, status);
        return success(BeanUtils.toBean(pageResult, HrTrainingPlanRespVO.class));
    }

    @PostMapping("/record/create")
    @Operation(summary = "创建培训记录")
    @PreAuthorize("@ss.hasPermission('system:hr-training:create')")
    public CommonResult<Long> createRecord(@Valid @RequestBody HrTrainingRecordSaveReqVO vo) {
        return success(trainingService.createRecord(BeanUtils.toBean(vo, HrTrainingRecordDO.class)));
    }

    @PutMapping("/record/update")
    @Operation(summary = "更新培训记录")
    @PreAuthorize("@ss.hasPermission('system:hr-training:update')")
    public CommonResult<Boolean> updateRecord(@Valid @RequestBody HrTrainingRecordSaveReqVO vo) {
        trainingService.updateRecord(BeanUtils.toBean(vo, HrTrainingRecordDO.class));
        return success(true);
    }

    @DeleteMapping("/record/delete")
    @Operation(summary = "删除培训记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-training:delete')")
    public CommonResult<Boolean> deleteRecord(@RequestParam("id") Long id) {
        trainingService.deleteRecord(id);
        return success(true);
    }

    @GetMapping("/record/get")
    @Operation(summary = "获得培训记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-training:query')")
    public CommonResult<HrTrainingRecordRespVO> getRecord(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(trainingService.getRecord(id), HrTrainingRecordRespVO.class));
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得培训记录分页")
    @PreAuthorize("@ss.hasPermission('system:hr-training:query')")
    public CommonResult<PageResult<HrTrainingRecordRespVO>> getRecordPage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "courseId", required = false) Long courseId,
            @RequestParam(value = "employeeId", required = false) Long employeeId) {
        PageResult<HrTrainingRecordDO> pageResult = trainingService.getRecordPage(pageNo, pageSize, courseId, employeeId);
        return success(BeanUtils.toBean(pageResult, HrTrainingRecordRespVO.class));
    }
}
