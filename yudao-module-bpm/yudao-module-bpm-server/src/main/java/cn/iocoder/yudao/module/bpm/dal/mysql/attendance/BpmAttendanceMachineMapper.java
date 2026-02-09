package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePageReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceMachineDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BpmAttendanceMachineMapper extends BaseMapperX<BpmAttendanceMachineDO> {

    default PageResult<BpmAttendanceMachineDO> selectPage(BpmAttendanceMachinePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmAttendanceMachineDO>()
                .likeIfPresent(BpmAttendanceMachineDO::getName, reqVO.getName())
                .likeIfPresent(BpmAttendanceMachineDO::getSerialNumber, reqVO.getSerialNumber())
                .eqIfPresent(BpmAttendanceMachineDO::getDeviceType, reqVO.getDeviceType())
                .eqIfPresent(BpmAttendanceMachineDO::getGroupId, reqVO.getGroupId())
                .eqIfPresent(BpmAttendanceMachineDO::getStatus, reqVO.getStatus())
                .orderByDesc(BpmAttendanceMachineDO::getId));
    }

    default BpmAttendanceMachineDO selectBySerialNumber(String serialNumber) {
        return selectOne(BpmAttendanceMachineDO::getSerialNumber, serialNumber);
    }

}
