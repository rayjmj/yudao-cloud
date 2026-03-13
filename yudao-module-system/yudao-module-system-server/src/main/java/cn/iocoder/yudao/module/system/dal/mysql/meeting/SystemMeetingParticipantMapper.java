package cn.iocoder.yudao.module.system.dal.mysql.meeting;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingParticipantDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 在线会议参与人 Mapper
 *
 * @author yudao
 */
@Mapper
public interface SystemMeetingParticipantMapper extends BaseMapperX<SystemMeetingParticipantDO> {

    default List<SystemMeetingParticipantDO> selectByMeetingId(Long meetingId) {
        return selectList(new LambdaQueryWrapperX<SystemMeetingParticipantDO>()
                .eq(SystemMeetingParticipantDO::getMeetingId, meetingId));
    }

    /** 按会议 + 租户查询参与人（租户隔离，供 MeetingService 使用） */
    default List<SystemMeetingParticipantDO> selectByMeetingIdAndTenantId(Long meetingId, Long tenantId) {
        return selectList(new LambdaQueryWrapperX<SystemMeetingParticipantDO>()
                .eq(SystemMeetingParticipantDO::getMeetingId, meetingId)
                .eqIfPresent(SystemMeetingParticipantDO::getTenantId, tenantId));
    }

    default SystemMeetingParticipantDO selectByMeetingIdAndUserId(Long meetingId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<SystemMeetingParticipantDO>()
                .eq(SystemMeetingParticipantDO::getMeetingId, meetingId)
                .eq(SystemMeetingParticipantDO::getUserId, userId));
    }

    /** 按会议 + 用户 + 租户查询（租户隔离） */
    default SystemMeetingParticipantDO selectByMeetingIdAndUserIdAndTenantId(Long meetingId, Long userId, Long tenantId) {
        return selectOne(new LambdaQueryWrapperX<SystemMeetingParticipantDO>()
                .eq(SystemMeetingParticipantDO::getMeetingId, meetingId)
                .eq(SystemMeetingParticipantDO::getUserId, userId)
                .eqIfPresent(SystemMeetingParticipantDO::getTenantId, tenantId));
    }

    /** 商业级：参与人分页（按会议 + 租户） */
    default PageResult<SystemMeetingParticipantDO> selectPageByMeetingId(Long meetingId, Long tenantId, PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<SystemMeetingParticipantDO>()
                .eq(SystemMeetingParticipantDO::getMeetingId, meetingId)
                .eqIfPresent(SystemMeetingParticipantDO::getTenantId, tenantId)
                .orderByAsc(SystemMeetingParticipantDO::getId));
    }
}

