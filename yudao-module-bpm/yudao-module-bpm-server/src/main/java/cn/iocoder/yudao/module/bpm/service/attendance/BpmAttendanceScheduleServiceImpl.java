package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceScheduleBatchCreateReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceScheduleDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceScheduleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.ATTENDANCE_SCHEDULE_NOT_EXISTS;

@Service
@Validated
public class BpmAttendanceScheduleServiceImpl implements BpmAttendanceScheduleService {

    @Resource
    private BpmAttendanceScheduleMapper scheduleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreateSchedule(List<BpmAttendanceScheduleBatchCreateReqVO> createReqVOs) {
        for (BpmAttendanceScheduleBatchCreateReqVO reqVO : createReqVOs) {
            // 检查是否已存在（同一用户同一天），存在则更新
            BpmAttendanceScheduleDO existing = scheduleMapper.selectByUserIdAndDate(
                    reqVO.getUserId(), reqVO.getScheduleDate());
            if (existing != null) {
                existing.setShiftId(reqVO.getShiftId());
                existing.setGroupId(reqVO.getGroupId());
                scheduleMapper.updateById(existing);
            } else {
                BpmAttendanceScheduleDO schedule = BpmAttendanceScheduleDO.builder()
                        .groupId(reqVO.getGroupId())
                        .userId(reqVO.getUserId())
                        .scheduleDate(reqVO.getScheduleDate())
                        .shiftId(reqVO.getShiftId())
                        .build();
                scheduleMapper.insert(schedule);
            }
        }
    }

    @Override
    public void deleteSchedule(Long id) {
        validateScheduleExists(id);
        scheduleMapper.deleteById(id);
    }

    @Override
    public List<BpmAttendanceScheduleDO> getScheduleList(Long groupId, LocalDate startDate, LocalDate endDate) {
        return scheduleMapper.selectByGroupIdAndDateRange(groupId, startDate, endDate);
    }

    private void validateScheduleExists(Long id) {
        if (scheduleMapper.selectById(id) == null) {
            throw exception(ATTENDANCE_SCHEDULE_NOT_EXISTS);
        }
    }

}
