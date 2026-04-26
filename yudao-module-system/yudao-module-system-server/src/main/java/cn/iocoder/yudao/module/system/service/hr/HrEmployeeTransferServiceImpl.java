package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeSalaryDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeTransferDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrEmployeeMapper;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrEmployeeSalaryMapper;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrEmployeeTransferMapper;
import cn.iocoder.yudao.module.system.dal.mysql.user.AdminUserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.HR_EMPLOYEE_NOT_EXISTS;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.HR_EMPLOYEE_TRANSFER_NOT_EXISTS;

@Service
@Validated
@Slf4j
public class HrEmployeeTransferServiceImpl implements HrEmployeeTransferService {

    @Resource
    private HrEmployeeTransferMapper transferMapper;
    @Resource
    private HrEmployeeMapper employeeMapper;
    @Resource
    private AdminUserMapper adminUserMapper;
    @Resource
    private HrEmployeeSalaryMapper employeeSalaryMapper;

    @Override
    public Long createTransfer(HrEmployeeTransferDO transfer) {
        transfer.setStatus(0); // 草稿
        transferMapper.insert(transfer);
        return transfer.getId();
    }

    @Override
    public void updateTransfer(HrEmployeeTransferDO transfer) {
        HrEmployeeTransferDO existing = transferMapper.selectById(transfer.getId());
        if (existing == null) {
            throw exception(HR_EMPLOYEE_TRANSFER_NOT_EXISTS);
        }
        if (existing.getStatus() != 0 && existing.getStatus() != 3) {
            throw exception(HR_EMPLOYEE_TRANSFER_NOT_EXISTS);
        }
        transferMapper.updateById(transfer);
    }

    @Override
    public void deleteTransfer(Long id) {
        HrEmployeeTransferDO existing = transferMapper.selectById(id);
        if (existing == null) {
            throw exception(HR_EMPLOYEE_TRANSFER_NOT_EXISTS);
        }
        if (existing.getStatus() != 0) {
            throw exception(HR_EMPLOYEE_TRANSFER_NOT_EXISTS);
        }
        transferMapper.deleteById(id);
    }

    @Override
    public HrEmployeeTransferDO getTransfer(Long id) {
        return transferMapper.selectById(id);
    }

    @Override
    public PageResult<HrEmployeeTransferDO> getTransferPage(PageParam pageParam, Long employeeId, Integer transferType, Integer status) {
        return transferMapper.selectPage(pageParam, employeeId, transferType, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void effectTransfer(Long id) {
        HrEmployeeTransferDO transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw exception(HR_EMPLOYEE_TRANSFER_NOT_EXISTS);
        }
        HrEmployeeDO employee = employeeMapper.selectById(transfer.getEmployeeId());
        if (employee == null) {
            throw exception(HR_EMPLOYEE_NOT_EXISTS);
        }

        // 根据异动类型更新员工档案
        switch (transfer.getTransferType()) {
            case 1: // 调岗 → 更新系统用户的部门/岗位
                if (employee.getUserId() != null) {
                    AdminUserDO userUpdate = new AdminUserDO();
                    userUpdate.setId(employee.getUserId());
                    if (transfer.getNewDeptId() != null) {
                        userUpdate.setDeptId(transfer.getNewDeptId());
                    }
                    if (transfer.getNewPostId() != null) {
                        userUpdate.setPostIds(Set.of(transfer.getNewPostId()));
                    }
                    adminUserMapper.updateById(userUpdate);
                    log.info("[effectTransfer][transferId({}) 调岗生效: userId={}, newDeptId={}, newPostId={}]",
                            id, employee.getUserId(), transfer.getNewDeptId(), transfer.getNewPostId());
                }
                break;
            case 2: // 调薪 → 更新薪资档案
                if (transfer.getNewSalary() != null) {
                    HrEmployeeSalaryDO salaryRecord = employeeSalaryMapper.selectByEmployeeId(transfer.getEmployeeId());
                    if (salaryRecord != null) {
                        HrEmployeeSalaryDO salaryUpdate = new HrEmployeeSalaryDO();
                        salaryUpdate.setId(salaryRecord.getId());
                        salaryUpdate.setBaseSalary(transfer.getNewSalary());
                        salaryUpdate.setEffectiveDate(transfer.getEffectiveDate() != null
                                ? transfer.getEffectiveDate() : LocalDate.now());
                        employeeSalaryMapper.updateById(salaryUpdate);
                        log.info("[effectTransfer][transferId({}) 调薪生效: employeeId={}, newSalary={}]",
                                id, transfer.getEmployeeId(), transfer.getNewSalary());
                    }
                }
                break;
            case 3: // 晋升
            case 4: // 降级
                if (transfer.getNewJobLevel() != null) {
                    employeeMapper.updateById(HrEmployeeDO.builder()
                            .id(employee.getId())
                            .jobLevel(transfer.getNewJobLevel())
                            .build());
                }
                break;
            case 5: // 转正
                employeeMapper.updateById(HrEmployeeDO.builder()
                        .id(employee.getId())
                        .employeeType(1) // 正式
                        .regularizationDate(transfer.getEffectiveDate())
                        .build());
                break;
            case 6: // 离职
                employeeMapper.updateById(HrEmployeeDO.builder()
                        .id(employee.getId())
                        .status(1) // 离职
                        .leaveDate(transfer.getEffectiveDate() != null ? transfer.getEffectiveDate() : LocalDate.now())
                        .build());
                break;
            default:
                break;
        }

        // 更新异动状态为已生效
        transferMapper.updateById(HrEmployeeTransferDO.builder()
                .id(id)
                .status(2) // 已生效
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitTransfer(Long id) {
        HrEmployeeTransferDO transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw exception(HR_EMPLOYEE_TRANSFER_NOT_EXISTS);
        }
        // 仅草稿(0) 或 驳回(3) 状态可送审
        Integer current = transfer.getStatus();
        if (current != null && current != 0 && current != 3) {
            throw exception(HR_EMPLOYEE_TRANSFER_NOT_EXISTS);
        }
        transferMapper.updateById(HrEmployeeTransferDO.builder()
                .id(id)
                .status(1) // 审批中
                .build());

        // TODO: 接入 BPM 流程（参考 HrOnboardingServiceImpl.submitOnboarding）
        // 当项目已配置 BPM 流程时，使用 bpmProcessInstanceApi.createProcessInstance 发起，
        // 并通过 BpmHrEmployeeTransferStatusListener 回调 updateTransferStatus
        log.info("[submitTransfer][transferId({}) 已提交审批]", id);
    }

    @Override
    public void updateTransferStatus(Long id, Integer status) {
        HrEmployeeTransferDO transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw exception(HR_EMPLOYEE_TRANSFER_NOT_EXISTS);
        }
        transferMapper.updateById(HrEmployeeTransferDO.builder()
                .id(id)
                .status(status)
                .build());
    }
}
