package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.api.task.BpmProcessInstanceApi;
import cn.iocoder.yudao.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceCorrectionCreateReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceCorrectionDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceScheduleDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceCorrectionMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceRecordMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceScheduleMapper;
import cn.iocoder.yudao.module.bpm.service.attendance.listener.BpmAttendanceCorrectionStatusListener;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.Collections;

/**
 * 考勤补卡申请 Service 实现
 */
@Service
@Validated
public class BpmAttendanceCorrectionServiceImpl implements BpmAttendanceCorrectionService {

    @Resource
    private BpmAttendanceCorrectionMapper correctionMapper;

    @Resource
    private BpmProcessInstanceApi processInstanceApi;

    @Resource
    private BpmAttendanceRecordMapper recordMapper;

    @Resource
    private BpmAttendanceScheduleMapper scheduleMapper;

    @Resource
    private BpmAttendanceDailyService dailyService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCorrection(Long userId, BpmAttendanceCorrectionCreateReqVO reqVO) {
        // 1. 插入补卡申请
        BpmAttendanceCorrectionDO correction = BeanUtils.toBean(reqVO, BpmAttendanceCorrectionDO.class);
        correction.setUserId(userId);
        correction.setStatus(0); // 审批中
        correctionMapper.insert(correction);

        // 2. 发起 BPM 审批流程
        String processInstanceId = processInstanceApi.createProcessInstance(userId,
                new BpmProcessInstanceCreateReqDTO()
                        .setProcessDefinitionKey(BpmAttendanceCorrectionStatusListener.PROCESS_DEFINITION_KEY)
                        .setBusinessKey(String.valueOf(correction.getId()))
                        .setVariables(Collections.emptyMap())).getCheckedData();
        correctionMapper.updateById(new BpmAttendanceCorrectionDO()
                .setId(correction.getId())
                .setProcessInstanceId(processInstanceId));

        return correction.getId();
    }

    @Override
    public void updateCorrectionStatus(Long id, Integer status) {
        correctionMapper.updateById(new BpmAttendanceCorrectionDO()
                .setId(id)
                .setStatus(status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onApproved(Long correctionId) {
        BpmAttendanceCorrectionDO correction = correctionMapper.selectById(correctionId);
        if (correction == null || Integer.valueOf(1).equals(correction.getStatus())) {
            return;
        }
        // 1. 更新补卡状态为已通过
        correctionMapper.updateById(new BpmAttendanceCorrectionDO().setId(correctionId).setStatus(1));

        // 2. 查找排班获取 groupId/shiftId
        Long groupId = null;
        Long shiftId = null;
        BpmAttendanceScheduleDO schedule = scheduleMapper.selectByUserIdAndDate(
                correction.getUserId(), correction.getAttendanceDate());
        if (schedule != null) {
            groupId = schedule.getGroupId();
            shiftId = schedule.getShiftId();
        }

        // 3. 写入打卡记录（补卡来源，状态=补卡）
        BpmAttendanceRecordDO record = BpmAttendanceRecordDO.builder()
                .userId(correction.getUserId())
                .groupId(groupId)
                .shiftId(shiftId)
                .attendanceDate(correction.getAttendanceDate())
                .type(correction.getType())
                .checkTime(correction.getCorrectionTime())
                .status(4)
                .source(2)
                .locationResult(2)
                .build();
        recordMapper.insert(record);

        // 4. 重算当日汇总（仅该用户）
        LocalDate date = correction.getAttendanceDate();
        dailyService.calculateDailySummaryForUser(correction.getUserId(), date);
    }

    @Override
    public PageResult<BpmAttendanceCorrectionDO> getMyCorrectionPage(Long userId, PageParam pageParam) {
        return correctionMapper.selectMyPage(userId, pageParam);
    }

    @Override
    public PageResult<BpmAttendanceCorrectionDO> getCorrectionPage(PageParam pageParam, Integer status) {
        return correctionMapper.selectPage(pageParam, status);
    }

}
