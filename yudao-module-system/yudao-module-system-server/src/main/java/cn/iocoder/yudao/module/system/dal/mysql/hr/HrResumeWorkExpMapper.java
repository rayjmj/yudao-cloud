package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeWorkExpDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrResumeWorkExpMapper extends BaseMapperX<HrResumeWorkExpDO> {

    default List<HrResumeWorkExpDO> selectByResumeId(Long resumeId) {
        return selectList(new LambdaQueryWrapperX<HrResumeWorkExpDO>()
                .eq(HrResumeWorkExpDO::getResumeId, resumeId)
                .orderByDesc(HrResumeWorkExpDO::getStartDate));
    }

    default void deleteByResumeId(Long resumeId) {
        delete(new LambdaQueryWrapperX<HrResumeWorkExpDO>()
                .eq(HrResumeWorkExpDO::getResumeId, resumeId));
    }

}
