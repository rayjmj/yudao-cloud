package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceCheckInReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceCheckInRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceRecordPageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceTodayRespVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import jakarta.validation.Valid;

/**
 * 考勤打卡记录 Service
 */
public interface BpmAttendanceRecordService {

    /**
     * 获取今日打卡状态
     *
     * @param userId 当前用户 ID
     * @return 今日打卡状态
     */
    BpmAttendanceTodayRespVO getTodayAttendance(Long userId);

    /**
     * 打卡（上班/下班/外出）
     *
     * @param userId 当前用户 ID
     * @param reqVO  打卡请求
     * @return 打卡结果
     */
    BpmAttendanceCheckInRespVO checkIn(Long userId, @Valid BpmAttendanceCheckInReqVO reqVO);

    /**
     * 我的打卡记录分页
     *
     * @param userId 当前用户 ID
     * @param reqVO  分页请求
     * @return 分页结果
     */
    PageResult<BpmAttendanceRecordDO> getMyRecordPage(Long userId, BpmAttendanceRecordPageReqVO reqVO);

    /**
     * 管理端打卡记录分页
     *
     * @param reqVO 分页请求
     * @return 分页结果
     */
    PageResult<BpmAttendanceRecordDO> getRecordPage(BpmAttendanceRecordPageReqVO reqVO);

}
