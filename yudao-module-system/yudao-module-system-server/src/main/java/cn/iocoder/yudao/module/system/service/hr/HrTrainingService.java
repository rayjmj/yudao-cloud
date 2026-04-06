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

    /**
     * 更新培训计划状态（0草稿 -> 1进行中 -> 2已完成）
     *
     * @param planId 培训计划ID
     * @param status 目标状态
     */
    void updatePlanStatus(Long planId, Integer status);

    /**
     * 更新培训记录出勤状态
     *
     * @param recordId 培训记录ID
     * @param attendStatus 出勤状态
     */
    void updateRecordAttendance(Long recordId, Integer attendStatus);
}
