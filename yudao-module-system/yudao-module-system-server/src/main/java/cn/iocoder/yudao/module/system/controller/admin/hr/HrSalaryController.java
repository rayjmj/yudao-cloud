package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.service.hr.HrSalaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 薪资管理")
@RestController
@RequestMapping("/system/hr-salary")
@Validated
public class HrSalaryController {
    @Resource
    private HrSalaryService salaryService;

    @PostMapping("/structure/create")
    @Operation(summary = "创建薪资结构")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:create')")
    public CommonResult<Long> createStructure(@Valid @RequestBody HrSalaryStructureSaveReqVO vo) {
        return success(salaryService.createStructure(BeanUtils.toBean(vo, HrSalaryStructureDO.class), null));
    }

    @PutMapping("/structure/update")
    @Operation(summary = "更新薪资结构")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:update')")
    public CommonResult<Boolean> updateStructure(@Valid @RequestBody HrSalaryStructureSaveReqVO vo) {
        salaryService.updateStructure(BeanUtils.toBean(vo, HrSalaryStructureDO.class), null);
        return success(true);
    }

    @DeleteMapping("/structure/delete")
    @Operation(summary = "删除薪资结构")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-salary:delete')")
    public CommonResult<Boolean> deleteStructure(@RequestParam("id") Long id) {
        salaryService.deleteStructure(id);
        return success(true);
    }

    @GetMapping("/structure/get")
    @Operation(summary = "获得薪资结构")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-salary:query')")
    public CommonResult<HrSalaryStructureRespVO> getStructure(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(salaryService.getStructure(id), HrSalaryStructureRespVO.class));
    }

    @GetMapping("/structure/page")
    @Operation(summary = "获得薪资结构分页")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:query')")
    public CommonResult<PageResult<HrSalaryStructureRespVO>> getStructurePage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<HrSalaryStructureDO> pageResult = salaryService.getStructurePage(pageNo, pageSize, name, status);
        return success(BeanUtils.toBean(pageResult, HrSalaryStructureRespVO.class));
    }

    @PostMapping("/insurance-scheme/create")
    @Operation(summary = "创建社保方案")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:create')")
    public CommonResult<Long> createInsuranceScheme(@Valid @RequestBody HrSocialInsuranceSchemeSaveReqVO vo) {
        return success(salaryService.createInsuranceScheme(BeanUtils.toBean(vo, HrSocialInsuranceSchemeDO.class)));
    }

    @PutMapping("/insurance-scheme/update")
    @Operation(summary = "更新社保方案")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:update')")
    public CommonResult<Boolean> updateInsuranceScheme(@Valid @RequestBody HrSocialInsuranceSchemeSaveReqVO vo) {
        salaryService.updateInsuranceScheme(BeanUtils.toBean(vo, HrSocialInsuranceSchemeDO.class));
        return success(true);
    }

    @DeleteMapping("/insurance-scheme/delete")
    @Operation(summary = "删除社保方案")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-salary:delete')")
    public CommonResult<Boolean> deleteInsuranceScheme(@RequestParam("id") Long id) {
        salaryService.deleteInsuranceScheme(id);
        return success(true);
    }

    @GetMapping("/insurance-scheme/get")
    @Operation(summary = "获得社保方案")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-salary:query')")
    public CommonResult<HrSocialInsuranceSchemeRespVO> getInsuranceScheme(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(salaryService.getInsuranceScheme(id), HrSocialInsuranceSchemeRespVO.class));
    }

    @GetMapping("/insurance-scheme/page")
    @Operation(summary = "获得社保方案分页")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:query')")
    public CommonResult<PageResult<HrSocialInsuranceSchemeRespVO>> getInsuranceSchemePage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<HrSocialInsuranceSchemeDO> pageResult = salaryService.getInsuranceSchemePage(pageNo, pageSize, name, city, status);
        return success(BeanUtils.toBean(pageResult, HrSocialInsuranceSchemeRespVO.class));
    }

    @PostMapping("/employee-salary/create")
    @Operation(summary = "创建员工薪资档案")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:create')")
    public CommonResult<Long> createEmployeeSalary(@Valid @RequestBody HrEmployeeSalarySaveReqVO vo) {
        return success(salaryService.createEmployeeSalary(BeanUtils.toBean(vo, HrEmployeeSalaryDO.class)));
    }

    @PutMapping("/employee-salary/update")
    @Operation(summary = "更新员工薪资档案")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:update')")
    public CommonResult<Boolean> updateEmployeeSalary(@Valid @RequestBody HrEmployeeSalarySaveReqVO vo) {
        salaryService.updateEmployeeSalary(BeanUtils.toBean(vo, HrEmployeeSalaryDO.class));
        return success(true);
    }

    @DeleteMapping("/employee-salary/delete")
    @Operation(summary = "删除员工薪资档案")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-salary:delete')")
    public CommonResult<Boolean> deleteEmployeeSalary(@RequestParam("id") Long id) {
        salaryService.deleteEmployeeSalary(id);
        return success(true);
    }

    @GetMapping("/employee-salary/get")
    @Operation(summary = "获得员工薪资档案")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-salary:query')")
    public CommonResult<HrEmployeeSalaryRespVO> getEmployeeSalary(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(salaryService.getEmployeeSalary(id), HrEmployeeSalaryRespVO.class));
    }

    @GetMapping("/employee-salary/page")
    @Operation(summary = "获得员工薪资档案分页")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:query')")
    public CommonResult<PageResult<HrEmployeeSalaryRespVO>> getEmployeeSalaryPage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "employeeId", required = false) Long employeeId) {
        PageResult<HrEmployeeSalaryDO> pageResult = salaryService.getEmployeeSalaryPage(pageNo, pageSize, employeeId);
        return success(BeanUtils.toBean(pageResult, HrEmployeeSalaryRespVO.class));
    }

    @PostMapping("/record/create")
    @Operation(summary = "创建月度薪资")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:create')")
    public CommonResult<Long> createSalaryRecord(@Valid @RequestBody HrSalaryRecordSaveReqVO vo) {
        return success(salaryService.createSalaryRecord(BeanUtils.toBean(vo, HrSalaryRecordDO.class), null));
    }

    @PutMapping("/record/update")
    @Operation(summary = "更新月度薪资")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:update')")
    public CommonResult<Boolean> updateSalaryRecord(@Valid @RequestBody HrSalaryRecordSaveReqVO vo) {
        salaryService.updateSalaryRecord(BeanUtils.toBean(vo, HrSalaryRecordDO.class), null);
        return success(true);
    }

    @DeleteMapping("/record/delete")
    @Operation(summary = "删除月度薪资")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-salary:delete')")
    public CommonResult<Boolean> deleteSalaryRecord(@RequestParam("id") Long id) {
        salaryService.deleteSalaryRecord(id);
        return success(true);
    }

    @GetMapping("/record/get")
    @Operation(summary = "获得月度薪资")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-salary:query')")
    public CommonResult<HrSalaryRecordRespVO> getSalaryRecord(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(salaryService.getSalaryRecord(id), HrSalaryRecordRespVO.class));
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得月度薪资分页")
    @PreAuthorize("@ss.hasPermission('system:hr-salary:query')")
    public CommonResult<PageResult<HrSalaryRecordRespVO>> getSalaryRecordPage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "salaryMonth", required = false) String salaryMonth,
            @RequestParam(value = "deptId", required = false) Long deptId,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<HrSalaryRecordDO> pageResult = salaryService.getSalaryRecordPage(pageNo, pageSize, salaryMonth, deptId, status);
        return success(BeanUtils.toBean(pageResult, HrSalaryRecordRespVO.class));
    }
}
