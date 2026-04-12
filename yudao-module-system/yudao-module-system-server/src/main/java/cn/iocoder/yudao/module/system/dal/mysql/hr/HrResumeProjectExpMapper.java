package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeProjectExpDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrResumeProjectExpMapper extends BaseMapperX<HrResumeProjectExpDO> {

    default List<HrResumeProjectExpDO> selectByResumeId(Long resumeId) {
        return selectList(new LambdaQueryWrapperX<HrResumeProjectExpDO>()
                .eq(HrResumeProjectExpDO::getResumeId, resumeId)
                .orderByDesc(HrResumeProjectExpDO::getStartDate));
    }

    default void deleteByResumeId(Long resumeId) {
        delete(new LambdaQueryWrapperX<HrResumeProjectExpDO>()
                .eq(HrResumeProjectExpDO::getResumeId, resumeId));
    }

}
