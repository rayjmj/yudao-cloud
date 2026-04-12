package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrOnboardingDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrOnboardingMapper extends BaseMapperX<HrOnboardingDO> {

    default PageResult<HrOnboardingDO> selectPage(PageParam reqVO, String name, Integer status) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HrOnboardingDO>()
                .likeIfPresent(HrOnboardingDO::getName, name)
                .eqIfPresent(HrOnboardingDO::getStatus, status)
                .orderByDesc(HrOnboardingDO::getId));
    }

    default HrOnboardingDO selectByResumeId(Long resumeId) {
        return selectOne(new LambdaQueryWrapperX<HrOnboardingDO>()
                .eq(HrOnboardingDO::getResumeId, resumeId)
                .orderByDesc(HrOnboardingDO::getId)
                .last("LIMIT 1"));
    }

}
