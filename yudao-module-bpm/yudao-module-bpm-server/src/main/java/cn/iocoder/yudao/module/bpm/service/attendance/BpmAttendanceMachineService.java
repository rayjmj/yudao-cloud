package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePushReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePushRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachineSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceMachineDO;
import jakarta.validation.Valid;

/**
 * 考勤机管理 Service
 */
public interface BpmAttendanceMachineService {

    /**
     * 创建考勤机
     *
     * @param reqVO 创建信息
     * @return 考勤机 ID
     */
    Long createMachine(@Valid BpmAttendanceMachineSaveReqVO reqVO);

    /**
     * 更新考勤机
     *
     * @param reqVO 更新信息
     */
    void updateMachine(@Valid BpmAttendanceMachineSaveReqVO reqVO);

    /**
     * 删除考勤机
     *
     * @param id 编号
     */
    void deleteMachine(Long id);

    /**
     * 获取考勤机详情
     *
     * @param id 编号
     * @return 考勤机信息
     */
    BpmAttendanceMachineDO getMachine(Long id);

    /**
     * 考勤机分页查询
     *
     * @param reqVO 分页查询条件
     * @return 分页结果
     */
    PageResult<BpmAttendanceMachineDO> getMachinePage(BpmAttendanceMachinePageReqVO reqVO);

    /**
     * 考勤机心跳上报
     *
     * @param serialNumber  设备序列号
     * @param deviceSecret  设备密钥
     */
    void heartbeat(String serialNumber, String deviceSecret);

    /**
     * 考勤机批量推送打卡记录
     *
     * @param reqVO 推送请求
     * @return 推送结果
     */
    BpmAttendanceMachinePushRespVO pushRecords(@Valid BpmAttendanceMachinePushReqVO reqVO);

}
