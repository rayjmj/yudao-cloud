package cn.iocoder.yudao.module.system.dal.mysql.meeting;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingTranscriptionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 在线会议转写记录 Mapper
 *
 * @author yudao
 */
@Mapper
public interface SystemMeetingTranscriptionMapper extends BaseMapperX<SystemMeetingTranscriptionDO> {

    /** 按会议ID查询转写记录（按段落顺序） */
    default List<SystemMeetingTranscriptionDO> selectByMeetingId(Long meetingId) {
        return selectList(new LambdaQueryWrapperX<SystemMeetingTranscriptionDO>()
                .eq(SystemMeetingTranscriptionDO::getMeetingId, meetingId)
                .orderByAsc(SystemMeetingTranscriptionDO::getSegmentIndex));
    }

    /** 按会议 + 租户查询（租户隔离） */
    default List<SystemMeetingTranscriptionDO> selectByMeetingIdAndTenantId(Long meetingId, Long tenantId) {
        return selectList(new LambdaQueryWrapperX<SystemMeetingTranscriptionDO>()
                .eq(SystemMeetingTranscriptionDO::getMeetingId, meetingId)
                .eqIfPresent(SystemMeetingTranscriptionDO::getTenantId, tenantId)
                .orderByAsc(SystemMeetingTranscriptionDO::getSegmentIndex));
    }
}

