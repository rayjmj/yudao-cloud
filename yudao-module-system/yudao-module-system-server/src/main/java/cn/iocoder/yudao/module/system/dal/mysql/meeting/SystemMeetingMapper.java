package cn.iocoder.yudao.module.system.dal.mysql.meeting;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 在线会议 Mapper
 *
 * @author yudao
 */
@Mapper
public interface SystemMeetingMapper extends BaseMapperX<SystemMeetingDO> {

    /** 按主键 + 租户查询（租户隔离） */
    default SystemMeetingDO selectByIdAndTenantId(Long id, Long tenantId) {
        return selectOne(new LambdaQueryWrapperX<SystemMeetingDO>()
                .eq(SystemMeetingDO::getId, id)
                .eqIfPresent(SystemMeetingDO::getTenantId, tenantId));
    }

    /** 按 LiveKit 房间名查询（房间名唯一） */
    default SystemMeetingDO selectByRoomName(String roomName) {
        return selectOne(SystemMeetingDO::getRoomName, roomName);
    }
}

