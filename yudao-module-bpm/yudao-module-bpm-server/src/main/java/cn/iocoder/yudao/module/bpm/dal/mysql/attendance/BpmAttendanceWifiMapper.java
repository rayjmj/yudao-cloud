package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceWifiDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface BpmAttendanceWifiMapper extends BaseMapperX<BpmAttendanceWifiDO> {

    default List<BpmAttendanceWifiDO> selectByGroupId(Long groupId) {
        return selectList(new LambdaQueryWrapperX<BpmAttendanceWifiDO>()
                .eq(BpmAttendanceWifiDO::getGroupId, groupId));
    }

}
