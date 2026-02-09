package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceAntiCheatSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceAntiCheatDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceAntiCheatMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class BpmAttendanceAntiCheatServiceImpl implements BpmAttendanceAntiCheatService {

    @Resource
    private BpmAttendanceAntiCheatMapper antiCheatMapper;

    @Override
    public BpmAttendanceAntiCheatDO getAntiCheatByGroupId(Long groupId) {
        return antiCheatMapper.selectByGroupId(groupId);
    }

    @Override
    public void updateAntiCheat(BpmAttendanceAntiCheatSaveReqVO updateReqVO) {
        // 查询是否已存在
        BpmAttendanceAntiCheatDO existing = antiCheatMapper.selectByGroupId(updateReqVO.getGroupId());
        if (existing != null) {
            // 更新
            existing.setRequirePhoto(updateReqVO.getRequirePhoto());
            existing.setDetectMockLocation(updateReqVO.getDetectMockLocation());
            existing.setAllowPcCheck(updateReqVO.getAllowPcCheck());
            existing.setLimitDevice(updateReqVO.getLimitDevice());
            existing.setMaxDeviceCount(updateReqVO.getMaxDeviceCount());
            antiCheatMapper.updateById(existing);
        } else {
            // 创建
            BpmAttendanceAntiCheatDO newConfig = BpmAttendanceAntiCheatDO.builder()
                    .groupId(updateReqVO.getGroupId())
                    .requirePhoto(updateReqVO.getRequirePhoto())
                    .detectMockLocation(updateReqVO.getDetectMockLocation())
                    .allowPcCheck(updateReqVO.getAllowPcCheck())
                    .limitDevice(updateReqVO.getLimitDevice())
                    .maxDeviceCount(updateReqVO.getMaxDeviceCount())
                    .build();
            antiCheatMapper.insert(newConfig);
        }
    }

}
