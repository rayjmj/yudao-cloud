package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceGroupPageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceGroupSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceGroupDO;

import java.util.List;

/**
 * 考勤组 Service 接口
 */
public interface BpmAttendanceGroupService {

    /**
     * 创建考勤组
     */
    Long createGroup(BpmAttendanceGroupSaveReqVO createReqVO);

    /**
     * 更新考勤组
     */
    void updateGroup(BpmAttendanceGroupSaveReqVO updateReqVO);

    /**
     * 删除考勤组
     */
    void deleteGroup(Long id);

    /**
     * 获取考勤组
     */
    BpmAttendanceGroupDO getGroup(Long id);

    /**
     * 获取考勤组分页
     */
    PageResult<BpmAttendanceGroupDO> getGroupPage(BpmAttendanceGroupPageReqVO pageReqVO);

    /**
     * 获取考勤组精简列表（用于下拉选择）
     */
    List<BpmAttendanceGroupDO> getGroupSimpleList();

}
