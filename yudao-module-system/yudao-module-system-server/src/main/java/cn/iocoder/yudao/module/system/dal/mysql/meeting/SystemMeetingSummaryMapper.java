package cn.iocoder.yudao.module.system.dal.mysql.meeting;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingSummaryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 在线会议纪要 Mapper
 *
 * @author yudao
 */
@Mapper
public interface SystemMeetingSummaryMapper extends BaseMapperX<SystemMeetingSummaryDO> {

    default List<SystemMeetingSummaryDO> selectByMeetingId(Long meetingId) {
        return selectList(new LambdaQueryWrapperX<SystemMeetingSummaryDO>()
                .eq(SystemMeetingSummaryDO::getMeetingId, meetingId));
    }

    /** 按会议 + 租户查询纪要（租户隔离） */
    default List<SystemMeetingSummaryDO> selectByMeetingIdAndTenantId(Long meetingId, Long tenantId) {
        return selectList(new LambdaQueryWrapperX<SystemMeetingSummaryDO>()
                .eq(SystemMeetingSummaryDO::getMeetingId, meetingId)
                .eqIfPresent(SystemMeetingSummaryDO::getTenantId, tenantId));
    }
}

