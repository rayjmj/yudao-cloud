package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import java.util.List;

public interface HrTrainingService {
    Long createPlan(HrTrainingPlanDO plan, List<HrTrainingCourseDO> courses);
    void updatePlan(HrTrainingPlanDO plan, List<HrTrainingCourseDO> courses);
    void deletePlan(Long id);
    HrTrainingPlanDO getPlan(Long id);
    PageResult<HrTrainingPlanDO> getPlanPage(Integer pageNo, Integer pageSize, String name, Integer status);
    List<HrTrainingCourseDO> getCourseList(Long planId);

    Long createRecord(HrTrainingRecordDO record);
    void updateRecord(HrTrainingRecordDO record);
    void deleteRecord(Long id);
    HrTrainingRecordDO getRecord(Long id);
    PageResult<HrTrainingRecordDO> getRecordPage(Integer pageNo, Integer pageSize, Long courseId, Long employeeId);
}
