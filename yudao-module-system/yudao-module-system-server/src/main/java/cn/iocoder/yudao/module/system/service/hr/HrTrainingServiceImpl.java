package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.dal.mysql.hr.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.util.List;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class HrTrainingServiceImpl implements HrTrainingService {
    @Resource
    private HrTrainingPlanMapper planMapper;
    @Resource
    private HrTrainingCourseMapper courseMapper;
    @Resource
    private HrTrainingRecordMapper recordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPlan(HrTrainingPlanDO plan, List<HrTrainingCourseDO> courses) {
        planMapper.insert(plan);
        if (courses != null) {
            courses.forEach(course -> {
                course.setPlanId(plan.getId());
                courseMapper.insert(course);
            });
        }
        return plan.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePlan(HrTrainingPlanDO plan, List<HrTrainingCourseDO> courses) {
        if (planMapper.selectById(plan.getId()) == null) throw exception(HR_TRAINING_PLAN_NOT_EXISTS);
        planMapper.updateById(plan);
        if (courses != null) {
            courseMapper.deleteByPlanId(plan.getId());
            courses.forEach(course -> {
                course.setPlanId(plan.getId());
                courseMapper.insert(course);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlan(Long id) {
        if (planMapper.selectById(id) == null) throw exception(HR_TRAINING_PLAN_NOT_EXISTS);
        planMapper.deleteById(id);
        courseMapper.deleteByPlanId(id);
    }

    @Override
    public HrTrainingPlanDO getPlan(Long id) {
        return planMapper.selectById(id);
    }

    @Override
    public PageResult<HrTrainingPlanDO> getPlanPage(Integer pageNo, Integer pageSize, String name, Integer status) {
        return planMapper.selectPage(pageNo, pageSize, name, status);
    }

    @Override
    public List<HrTrainingCourseDO> getCourseList(Long planId) {
        return courseMapper.selectListByPlanId(planId);
    }

    @Override
    public Long createRecord(HrTrainingRecordDO record) {
        recordMapper.insert(record);
        return record.getId();
    }

    @Override
    public void updateRecord(HrTrainingRecordDO record) {
        recordMapper.updateById(record);
    }

    @Override
    public void deleteRecord(Long id) {
        recordMapper.deleteById(id);
    }

    @Override
    public HrTrainingRecordDO getRecord(Long id) {
        return recordMapper.selectById(id);
    }

    @Override
    public PageResult<HrTrainingRecordDO> getRecordPage(Integer pageNo, Integer pageSize, Long courseId, Long employeeId) {
        return recordMapper.selectPage(pageNo, pageSize, courseId, employeeId);
    }
}
