package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceGroupPageReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceGroupDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BpmAttendanceGroupMapper extends BaseMapperX<BpmAttendanceGroupDO> {

    default PageResult<BpmAttendanceGroupDO> selectPage(BpmAttendanceGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmAttendanceGroupDO>()
                .likeIfPresent(BpmAttendanceGroupDO::getName, reqVO.getName())
                .eqIfPresent(BpmAttendanceGroupDO::getType, reqVO.getType())
                .eqIfPresent(BpmAttendanceGroupDO::getStatus, reqVO.getStatus())
                .orderByDesc(BpmAttendanceGroupDO::getId));
    }

}
