package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceLocationSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceLocationDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceLocationMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.ATTENDANCE_LOCATION_NOT_EXISTS;

@Service
@Validated
public class BpmAttendanceLocationServiceImpl implements BpmAttendanceLocationService {

    @Resource
    private BpmAttendanceLocationMapper locationMapper;

    @Override
    public Long createLocation(BpmAttendanceLocationSaveReqVO createReqVO) {
        BpmAttendanceLocationDO location = BpmAttendanceLocationDO.builder()
                .groupId(createReqVO.getGroupId())
                .name(createReqVO.getName())
                .address(createReqVO.getAddress())
                .latitude(createReqVO.getLatitude())
                .longitude(createReqVO.getLongitude())
                .radius(createReqVO.getRadius())
                .build();
        locationMapper.insert(location);
        return location.getId();
    }

    @Override
    public void updateLocation(BpmAttendanceLocationSaveReqVO updateReqVO) {
        validateLocationExists(updateReqVO.getId());
        BpmAttendanceLocationDO updateObj = BpmAttendanceLocationDO.builder()
                .id(updateReqVO.getId())
                .groupId(updateReqVO.getGroupId())
                .name(updateReqVO.getName())
                .address(updateReqVO.getAddress())
                .latitude(updateReqVO.getLatitude())
                .longitude(updateReqVO.getLongitude())
                .radius(updateReqVO.getRadius())
                .build();
        locationMapper.updateById(updateObj);
    }

    @Override
    public void deleteLocation(Long id) {
        validateLocationExists(id);
        locationMapper.deleteById(id);
    }

    @Override
    public List<BpmAttendanceLocationDO> getLocationListByGroupId(Long groupId) {
        return locationMapper.selectByGroupId(groupId);
    }

    private void validateLocationExists(Long id) {
        if (locationMapper.selectById(id) == null) {
            throw exception(ATTENDANCE_LOCATION_NOT_EXISTS);
        }
    }

}
