package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceShiftSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceShiftDO;

import java.util.List;

/**
 * 班次 Service 接口
 */
public interface BpmAttendanceShiftService {

    /**
     * 创建班次
     */
    Long createShift(BpmAttendanceShiftSaveReqVO createReqVO);

    /**
     * 更新班次
     */
    void updateShift(BpmAttendanceShiftSaveReqVO updateReqVO);

    /**
     * 删除班次
     */
    void deleteShift(Long id);

    /**
     * 获取指定考勤组的班次列表
     */
    List<BpmAttendanceShiftDO> getShiftListByGroupId(Long groupId);

}
