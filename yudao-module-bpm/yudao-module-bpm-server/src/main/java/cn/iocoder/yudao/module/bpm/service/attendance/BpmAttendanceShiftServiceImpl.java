package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceShiftSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceShiftDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceShiftMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.ATTENDANCE_SHIFT_NOT_EXISTS;

@Service
@Validated
public class BpmAttendanceShiftServiceImpl implements BpmAttendanceShiftService {

    @Resource
    private BpmAttendanceShiftMapper shiftMapper;

    @Override
    public Long createShift(BpmAttendanceShiftSaveReqVO createReqVO) {
        BpmAttendanceShiftDO shift = BpmAttendanceShiftDO.builder()
                .groupId(createReqVO.getGroupId())
                .name(createReqVO.getName())
                .checkInTime(createReqVO.getCheckInTime())
                .checkInStart(createReqVO.getCheckInStart())
                .checkInEnd(createReqVO.getCheckInEnd())
                .checkOutTime(createReqVO.getCheckOutTime())
                .checkOutStart(createReqVO.getCheckOutStart())
                .checkOutEnd(createReqVO.getCheckOutEnd())
                .lateMinutes(createReqVO.getLateMinutes())
                .earlyMinutes(createReqVO.getEarlyMinutes())
                .flexibleMinutes(createReqVO.getFlexibleMinutes())
                .workHours(createReqVO.getWorkHours())
                .build();
        shiftMapper.insert(shift);
        return shift.getId();
    }

    @Override
    public void updateShift(BpmAttendanceShiftSaveReqVO updateReqVO) {
        validateShiftExists(updateReqVO.getId());
        BpmAttendanceShiftDO updateObj = BpmAttendanceShiftDO.builder()
                .id(updateReqVO.getId())
                .groupId(updateReqVO.getGroupId())
                .name(updateReqVO.getName())
                .checkInTime(updateReqVO.getCheckInTime())
                .checkInStart(updateReqVO.getCheckInStart())
                .checkInEnd(updateReqVO.getCheckInEnd())
                .checkOutTime(updateReqVO.getCheckOutTime())
                .checkOutStart(updateReqVO.getCheckOutStart())
                .checkOutEnd(updateReqVO.getCheckOutEnd())
                .lateMinutes(updateReqVO.getLateMinutes())
                .earlyMinutes(updateReqVO.getEarlyMinutes())
                .flexibleMinutes(updateReqVO.getFlexibleMinutes())
                .workHours(updateReqVO.getWorkHours())
                .build();
        shiftMapper.updateById(updateObj);
    }

    @Override
    public void deleteShift(Long id) {
        validateShiftExists(id);
        shiftMapper.deleteById(id);
    }

    @Override
    public List<BpmAttendanceShiftDO> getShiftListByGroupId(Long groupId) {
        return shiftMapper.selectByGroupId(groupId);
    }

    private void validateShiftExists(Long id) {
        if (shiftMapper.selectById(id) == null) {
            throw exception(ATTENDANCE_SHIFT_NOT_EXISTS);
        }
    }

}
