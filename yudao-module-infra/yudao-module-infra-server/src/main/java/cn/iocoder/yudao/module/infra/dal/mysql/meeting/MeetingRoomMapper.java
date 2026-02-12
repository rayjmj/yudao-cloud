package cn.iocoder.yudao.module.infra.dal.mysql.meeting;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingRoomPageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingRoomDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 会议室 Mapper
 */
@Mapper
public interface MeetingRoomMapper extends BaseMapperX<MeetingRoomDO> {

    default PageResult<MeetingRoomDO> selectPage(MeetingRoomPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MeetingRoomDO>()
                .likeIfPresent(MeetingRoomDO::getName, reqVO.getName())
                .likeIfPresent(MeetingRoomDO::getLocation, reqVO.getLocation())
                .eqIfPresent(MeetingRoomDO::getStatus, reqVO.getStatus())
                .orderByAsc(MeetingRoomDO::getSort)
                .orderByDesc(MeetingRoomDO::getId));
    }

    default List<MeetingRoomDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<MeetingRoomDO>()
                .eqIfPresent(MeetingRoomDO::getStatus, status)
                .orderByAsc(MeetingRoomDO::getSort)
                .orderByDesc(MeetingRoomDO::getId));
    }
}
