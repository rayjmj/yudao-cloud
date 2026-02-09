package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceAntiCheatDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BpmAttendanceAntiCheatMapper extends BaseMapperX<BpmAttendanceAntiCheatDO> {

    default BpmAttendanceAntiCheatDO selectByGroupId(Long groupId) {
        return selectOne(new LambdaQueryWrapperX<BpmAttendanceAntiCheatDO>()
                .eq(BpmAttendanceAntiCheatDO::getGroupId, groupId));
    }

}
