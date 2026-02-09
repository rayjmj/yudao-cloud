package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceScheduleBatchCreateReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceScheduleDO;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班 Service 接口
 */
public interface BpmAttendanceScheduleService {

    /**
     * 批量创建排班
     */
    void batchCreateSchedule(List<BpmAttendanceScheduleBatchCreateReqVO> createReqVOs);

    /**
     * 删除排班
     */
    void deleteSchedule(Long id);

    /**
     * 获取排班列表
     */
    List<BpmAttendanceScheduleDO> getScheduleList(Long groupId, LocalDate startDate, LocalDate endDate);

}
