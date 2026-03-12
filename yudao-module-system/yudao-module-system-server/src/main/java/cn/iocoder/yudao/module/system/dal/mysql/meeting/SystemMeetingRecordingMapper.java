package cn.iocoder.yudao.module.system.dal.mysql.meeting;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingRecordingDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 会议录制 Mapper
 *
 * @author yudao
 */
@Mapper
public interface SystemMeetingRecordingMapper extends BaseMapperX<SystemMeetingRecordingDO> {

    default List<SystemMeetingRecordingDO> selectByMeetingIdAndTenantId(Long meetingId, Long tenantId) {
        return selectList(new LambdaQueryWrapperX<SystemMeetingRecordingDO>()
                .eq(SystemMeetingRecordingDO::getMeetingId, meetingId)
                .eqIfPresent(SystemMeetingRecordingDO::getTenantId, tenantId)
                .orderByDesc(SystemMeetingRecordingDO::getCreateTime));
    }

    default SystemMeetingRecordingDO selectByEgressId(String egressId) {
        return selectOne(SystemMeetingRecordingDO::getEgressId, egressId);
    }

    default SystemMeetingRecordingDO selectRunningByMeetingId(Long meetingId, Long tenantId) {
        return selectOne(new LambdaQueryWrapperX<SystemMeetingRecordingDO>()
                .eq(SystemMeetingRecordingDO::getMeetingId, meetingId)
                .eqIfPresent(SystemMeetingRecordingDO::getTenantId, tenantId)
                .in(SystemMeetingRecordingDO::getStatus, "STARTING", "RUNNING")); // EGRESS_ACTIVE
    }
}
