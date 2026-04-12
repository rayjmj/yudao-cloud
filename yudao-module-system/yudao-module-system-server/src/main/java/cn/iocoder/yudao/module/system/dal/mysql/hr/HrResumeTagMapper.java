package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeTagDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrResumeTagMapper extends BaseMapperX<HrResumeTagDO> {

    default List<HrResumeTagDO> selectByResumeId(Long resumeId) {
        return selectList(HrResumeTagDO::getResumeId, resumeId);
    }

    default void deleteByResumeId(Long resumeId) {
        delete(new LambdaQueryWrapperX<HrResumeTagDO>()
                .eq(HrResumeTagDO::getResumeId, resumeId));
    }

    default void deleteByResumeIdAndTagIds(Long resumeId, List<Long> tagIds) {
        delete(new LambdaQueryWrapperX<HrResumeTagDO>()
                .eq(HrResumeTagDO::getResumeId, resumeId)
                .in(HrResumeTagDO::getTagId, tagIds));
    }

}
