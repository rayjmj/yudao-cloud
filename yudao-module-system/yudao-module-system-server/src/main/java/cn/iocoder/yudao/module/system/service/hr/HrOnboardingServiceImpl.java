package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrEmployeeSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrOnboardingSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrOnboardingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeDO;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrOnboardingMapper;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrResumeMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class HrOnboardingServiceImpl implements HrOnboardingService {

    public static final String PROCESS_KEY = "hr_onboarding";

    @Resource
    private HrOnboardingMapper onboardingMapper;
    @Resource
    private HrResumeMapper resumeMapper;
    @Resource
    @Lazy
    private HrEmployeeService employeeService;
    @Resource
    private HrResumeFollowUpService followUpService;

    @Override
    public Long createOnboarding(HrOnboardingSaveReqVO createReqVO) {
        // 校验简历存在
        HrResumeDO resume = resumeMapper.selectById(createReqVO.getResumeId());
        if (resume == null) {
            throw exception(HR_RESUME_NOT_EXISTS);
        }
        HrOnboardingDO onboarding = BeanUtils.toBean(createReqVO, HrOnboardingDO.class);
        if (onboarding.getName() == null || onboarding.getName().isEmpty()) {
            onboarding.setName(resume.getName());
        }
        onboarding.setStatus(0); // 待审批
        onboardingMapper.insert(onboarding);
        return onboarding.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitOnboarding(Long id) {
        HrOnboardingDO onboarding = onboardingMapper.selectById(id);
        if (onboarding == null) {
            throw exception(HR_ONBOARDING_NOT_EXISTS);
        }
        // 更新状态为审批中
        HrOnboardingDO updateObj = new HrOnboardingDO();
        updateObj.setId(id);
        updateObj.setStatus(1); // 审批中
        onboardingMapper.updateById(updateObj);

        // 记录跟进
        followUpService.createFollowUp(onboarding.getResumeId(), 1,
                "提交入职审批", null, null);

        // TODO: 接入BPM流程
        // 当项目已配置BPM流程时，取消下面注释：
        // Map<String, Object> variables = new HashMap<>();
        // variables.put("salary", onboarding.getSalary());
        // String processInstanceId = processInstanceApi.createProcessInstance(userId,
        //     new BpmProcessInstanceCreateReqDTO()
        //         .setProcessDefinitionKey(PROCESS_KEY)
        //         .setVariables(variables)
        //         .setBusinessKey(String.valueOf(id))
        // ).getCheckedData();
        // onboardingMapper.updateById(new HrOnboardingDO().setId(id).setProcessInstanceId(processInstanceId));
    }

    @Override
    public HrOnboardingDO getOnboarding(Long id) {
        return onboardingMapper.selectById(id);
    }

    @Override
    public PageResult<HrOnboardingDO> getOnboardingPage(PageParam pageParam, String name, Integer status) {
        return onboardingMapper.selectPage(pageParam, name, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onBpmApproved(Long onboardingId) {
        HrOnboardingDO onboarding = onboardingMapper.selectById(onboardingId);
        if (onboarding == null) {
            log.warn("[onBpmApproved][onboardingId({}) 不存在]", onboardingId);
            return;
        }
        // 更新状态为已通过
        onboardingMapper.updateById(new HrOnboardingDO().setId(onboardingId).setStatus(2));

        // 更新简历状态为已入职
        HrResumeDO resumeUpdate = new HrResumeDO();
        resumeUpdate.setId(onboarding.getResumeId());
        resumeUpdate.setStatus(4); // 已入职
        resumeMapper.updateById(resumeUpdate);

        // 自动创建员工档案
        try {
            HrEmployeeSaveReqVO empReq = new HrEmployeeSaveReqVO();
            HrResumeDO resume = resumeMapper.selectById(onboarding.getResumeId());
            if (resume != null) {
                empReq.setName(resume.getName());
                empReq.setGender(resume.getGender());
                empReq.setBirthDate(resume.getBirthDate());
                empReq.setEducation(resume.getHighestEducation());
            }
            empReq.setEntryDate(onboarding.getEntryDate());
            empReq.setEmployeeType(2); // 试用
            empReq.setStatus(0); // 在职
            Long employeeId = employeeService.createEmployee(empReq);
            // 更新入职审批的员工ID
            onboardingMapper.updateById(new HrOnboardingDO().setId(onboardingId).setEmployeeId(employeeId));
            log.info("[onBpmApproved][onboardingId({}) 自动创建员工档案 employeeId={}]", onboardingId, employeeId);
        } catch (Exception e) {
            log.error("[onBpmApproved][onboardingId({}) 自动创建员工档案失败]", onboardingId, e);
        }

        // 记录跟进
        followUpService.createFollowUp(onboarding.getResumeId(), 1,
                "入职审批通过", 3, 4);
    }

    @Override
    public void onBpmRejected(Long onboardingId) {
        HrOnboardingDO onboarding = onboardingMapper.selectById(onboardingId);
        if (onboarding == null) {
            log.warn("[onBpmRejected][onboardingId({}) 不存在]", onboardingId);
            return;
        }
        onboardingMapper.updateById(new HrOnboardingDO().setId(onboardingId).setStatus(3));
        // 记录跟进
        followUpService.createFollowUp(onboarding.getResumeId(), 1,
                "入职审批驳回", null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveOnboarding(Long id) {
        HrOnboardingDO onboarding = onboardingMapper.selectById(id);
        if (onboarding == null) {
            throw exception(HR_ONBOARDING_NOT_EXISTS);
        }
        // 只有待审批(0)和审批中(1)可以通过
        if (onboarding.getStatus() != 0 && onboarding.getStatus() != 1) {
            throw exception(HR_ONBOARDING_STATUS_INVALID);
        }
        // 复用 BPM 审批通过逻辑
        onBpmApproved(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectOnboarding(Long id, String reason) {
        HrOnboardingDO onboarding = onboardingMapper.selectById(id);
        if (onboarding == null) {
            throw exception(HR_ONBOARDING_NOT_EXISTS);
        }
        if (onboarding.getStatus() != 0 && onboarding.getStatus() != 1) {
            throw exception(HR_ONBOARDING_STATUS_INVALID);
        }
        onboardingMapper.updateById(new HrOnboardingDO().setId(id).setStatus(3));
        // 记录跟进
        String content = "入职审批驳回";
        if (reason != null && !reason.isEmpty()) {
            content += "，原因：" + reason;
        }
        followUpService.createFollowUp(onboarding.getResumeId(), 1, content, null, null);
    }

}
