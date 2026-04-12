package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeFollowUpDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrResumeFollowUpMapper extends BaseMapperX<HrResumeFollowUpDO> {

    default List<HrResumeFollowUpDO> selectByResumeId(Long resumeId) {
        return selectList(new LambdaQueryWrapperX<HrResumeFollowUpDO>()
                .eq(HrResumeFollowUpDO::getResumeId, resumeId)
                .orderByDesc(HrResumeFollowUpDO::getId));
    }

}
