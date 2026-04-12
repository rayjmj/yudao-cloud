package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrInterviewRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrInterviewRecordMapper extends BaseMapperX<HrInterviewRecordDO> {

    default List<HrInterviewRecordDO> selectByResumeId(Long resumeId) {
        return selectList(new LambdaQueryWrapperX<HrInterviewRecordDO>()
                .eq(HrInterviewRecordDO::getResumeId, resumeId)
                .orderByAsc(HrInterviewRecordDO::getRound));
    }

    default int selectMaxRoundByResumeId(Long resumeId) {
        List<HrInterviewRecordDO> list = selectList(new LambdaQueryWrapperX<HrInterviewRecordDO>()
                .eq(HrInterviewRecordDO::getResumeId, resumeId)
                .orderByDesc(HrInterviewRecordDO::getRound)
                .last("LIMIT 1"));
        return list.isEmpty() ? 0 : list.get(0).getRound();
    }

}
