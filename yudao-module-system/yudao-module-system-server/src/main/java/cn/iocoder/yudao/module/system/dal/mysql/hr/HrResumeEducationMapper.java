package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeEducationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrResumeEducationMapper extends BaseMapperX<HrResumeEducationDO> {

    default List<HrResumeEducationDO> selectByResumeId(Long resumeId) {
        return selectList(new LambdaQueryWrapperX<HrResumeEducationDO>()
                .eq(HrResumeEducationDO::getResumeId, resumeId)
                .orderByDesc(HrResumeEducationDO::getStartDate));
    }

    default void deleteByResumeId(Long resumeId) {
        delete(new LambdaQueryWrapperX<HrResumeEducationDO>()
                .eq(HrResumeEducationDO::getResumeId, resumeId));
    }

}
