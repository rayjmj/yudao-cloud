package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceLocationSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceLocationDO;

import java.util.List;

/**
 * 打卡地点 Service 接口
 */
public interface BpmAttendanceLocationService {

    /**
     * 创建打卡地点
     */
    Long createLocation(BpmAttendanceLocationSaveReqVO createReqVO);

    /**
     * 更新打卡地点
     */
    void updateLocation(BpmAttendanceLocationSaveReqVO updateReqVO);

    /**
     * 删除打卡地点
     */
    void deleteLocation(Long id);

    /**
     * 获取指定考勤组的地点列表
     */
    List<BpmAttendanceLocationDO> getLocationListByGroupId(Long groupId);

}
