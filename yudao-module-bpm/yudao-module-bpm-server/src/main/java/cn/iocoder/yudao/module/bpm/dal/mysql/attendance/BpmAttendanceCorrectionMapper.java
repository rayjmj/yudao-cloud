package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceCorrectionDO;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BpmAttendanceCorrectionMapper extends BaseMapperX<BpmAttendanceCorrectionDO> {

    default PageResult<BpmAttendanceCorrectionDO> selectMyPage(Long userId, PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<BpmAttendanceCorrectionDO>()
                .eq(BpmAttendanceCorrectionDO::getUserId, userId)
                .orderByDesc(BpmAttendanceCorrectionDO::getId));
    }

    default PageResult<BpmAttendanceCorrectionDO> selectPage(PageParam pageParam, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<BpmAttendanceCorrectionDO>()
                .eqIfPresent(BpmAttendanceCorrectionDO::getStatus, status)
                .orderByDesc(BpmAttendanceCorrectionDO::getId));
    }

}
