package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceCorrectionCreateReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceCorrectionDO;
import jakarta.validation.Valid;

/**
 * 考勤补卡申请 Service
 */
public interface BpmAttendanceCorrectionService {

    /**
     * 发起补卡申请
     *
     * @param userId 当前用户 ID
     * @param reqVO  补卡请求
     * @return 补卡申请 ID
     */
    Long createCorrection(Long userId, @Valid BpmAttendanceCorrectionCreateReqVO reqVO);

    /**
     * 更新补卡审批状态（BPM 回调）
     *
     * @param id     补卡申请 ID
     * @param status 审批状态
     */
    void updateCorrectionStatus(Long id, Integer status);

    /**
     * 补卡审批通过时回写：更新补卡状态、写入打卡记录、重算当日汇总
     *
     * @param correctionId 补卡申请 ID（businessKey）
     */
    void onApproved(Long correctionId);

    /**
     * 我的补卡申请分页
     *
     * @param userId    当前用户 ID
     * @param pageParam 分页参数
     * @return 分页结果
     */
    PageResult<BpmAttendanceCorrectionDO> getMyCorrectionPage(Long userId, PageParam pageParam);

    /**
     * 管理端补卡申请分页
     *
     * @param pageParam 分页参数
     * @param status    审批状态
     * @return 分页结果
     */
    PageResult<BpmAttendanceCorrectionDO> getCorrectionPage(PageParam pageParam, Integer status);

}
