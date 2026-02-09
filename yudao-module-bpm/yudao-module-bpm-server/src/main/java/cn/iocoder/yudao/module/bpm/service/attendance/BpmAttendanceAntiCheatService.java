package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceAntiCheatSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceAntiCheatDO;

/**
 * 防作弊配置 Service 接口
 */
public interface BpmAttendanceAntiCheatService {

    /**
     * 获取指定考勤组的防作弊配置
     */
    BpmAttendanceAntiCheatDO getAntiCheatByGroupId(Long groupId);

    /**
     * 更新防作弊配置（不存在则创建）
     */
    void updateAntiCheat(BpmAttendanceAntiCheatSaveReqVO updateReqVO);

}
