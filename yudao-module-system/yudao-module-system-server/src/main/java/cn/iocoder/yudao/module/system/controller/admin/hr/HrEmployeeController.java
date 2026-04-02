package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrEmployeeRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrEmployeeSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeDO;
import cn.iocoder.yudao.module.system.service.hr.HrEmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 员工档案")
@RestController
@RequestMapping("/system/hr-employee")
public class HrEmployeeController {

    @Resource
    private HrEmployeeService hrEmployeeService;

    @PostMapping("/create")
    @Operation(summary = "创建员工档案")
    @PreAuthorize("@ss.hasPermission('system:hr-employee:create')")
    public CommonResult<Long> createEmployee(@Valid @RequestBody HrEmployeeSaveReqVO createReqVO) {
        return success(hrEmployeeService.createEmployee(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新员工档案")
    @PreAuthorize("@ss.hasPermission('system:hr-employee:update')")
    public CommonResult<Boolean> updateEmployee(@Valid @RequestBody HrEmployeeSaveReqVO updateReqVO) {
        hrEmployeeService.updateEmployee(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除员工档案")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-employee:delete')")
    public CommonResult<Boolean> deleteEmployee(@RequestParam("id") Long id) {
        hrEmployeeService.deleteEmployee(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得员工档案")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:hr-employee:query')")
    public CommonResult<HrEmployeeRespVO> getEmployee(@RequestParam("id") Long id) {
        HrEmployeeDO employee = hrEmployeeService.getEmployee(id);
        return success(BeanUtils.toBean(employee, HrEmployeeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得员工档案分页")
    @PreAuthorize("@ss.hasPermission('system:hr-employee:query')")
    public CommonResult<PageResult<HrEmployeeRespVO>> getEmployeePage(PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "employeeNo", required = false) String employeeNo,
            @RequestParam(value = "employeeType", required = false) Integer employeeType,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<HrEmployeeDO> pageResult = hrEmployeeService.getEmployeePage(pageParam, name, employeeNo, employeeType, status);
        return success(BeanUtils.toBean(pageResult, HrEmployeeRespVO.class));
    }

}
