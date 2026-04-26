package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrEmployeeTransferRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrEmployeeTransferSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeTransferDO;
import cn.iocoder.yudao.module.system.service.hr.HrEmployeeTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 员工异动")
@RestController
@RequestMapping("/system/hr/employee-transfer")
@Validated
public class HrEmployeeTransferController {

    @Resource
    private HrEmployeeTransferService transferService;

    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:hr-employee-transfer:create')")
    @Operation(summary = "创建员工异动")
    public CommonResult<Long> createTransfer(@Valid @RequestBody HrEmployeeTransferSaveReqVO reqVO) {
        HrEmployeeTransferDO transfer = BeanUtils.toBean(reqVO, HrEmployeeTransferDO.class);
        return success(transferService.createTransfer(transfer));
    }

    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:hr-employee-transfer:update')")
    @Operation(summary = "更新员工异动")
    public CommonResult<Boolean> updateTransfer(@Valid @RequestBody HrEmployeeTransferSaveReqVO reqVO) {
        HrEmployeeTransferDO transfer = BeanUtils.toBean(reqVO, HrEmployeeTransferDO.class);
        transferService.updateTransfer(transfer);
        return success(true);
    }

    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:hr-employee-transfer:delete')")
    @Operation(summary = "删除员工异动")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> deleteTransfer(@RequestParam("id") Long id) {
        transferService.deleteTransfer(id);
        return success(true);
    }

    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:hr-employee-transfer:query')")
    @Operation(summary = "获得员工异动")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<HrEmployeeTransferRespVO> getTransfer(@RequestParam("id") Long id) {
        HrEmployeeTransferDO transfer = transferService.getTransfer(id);
        return success(BeanUtils.toBean(transfer, HrEmployeeTransferRespVO.class));
    }

    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:hr-employee-transfer:query')")
    @Operation(summary = "获得员工异动分页")
    public CommonResult<PageResult<HrEmployeeTransferRespVO>> getTransferPage(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Integer transferType,
            @RequestParam(required = false) Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        PageResult<HrEmployeeTransferDO> pageResult = transferService.getTransferPage(pageParam, employeeId, transferType, status);
        return success(BeanUtils.toBean(pageResult, HrEmployeeTransferRespVO.class));
    }

    @PostMapping("/effect")
    @PreAuthorize("@ss.hasPermission('system:hr-employee-transfer:update')")
    @Operation(summary = "生效员工异动（更新员工档案）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> effectTransfer(@RequestParam("id") Long id) {
        transferService.effectTransfer(id);
        return success(true);
    }

    @PutMapping("/submit")
    @PreAuthorize("@ss.hasPermission('system:hr-employee-transfer:update')")
    @Operation(summary = "提交员工异动审批")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> submitTransfer(@RequestParam("id") Long id) {
        transferService.submitTransfer(id);
        return success(true);
    }
}
