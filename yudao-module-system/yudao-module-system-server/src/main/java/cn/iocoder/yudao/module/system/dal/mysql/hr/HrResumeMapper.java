package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrResumeMapper extends BaseMapperX<HrResumeDO> {

    default PageResult<HrResumeDO> selectPage(PageParam reqVO, String name, String phone,
                                               Integer source, Integer status, Integer highestEducation,
                                               Long talentPoolId) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HrResumeDO>()
                .likeIfPresent(HrResumeDO::getName, name)
                .likeIfPresent(HrResumeDO::getPhone, phone)
                .eqIfPresent(HrResumeDO::getSource, source)
                .eqIfPresent(HrResumeDO::getStatus, status)
                .eqIfPresent(HrResumeDO::getHighestEducation, highestEducation)
                .eqIfPresent(HrResumeDO::getTalentPoolId, talentPoolId)
                .orderByDesc(HrResumeDO::getId));
    }

    default HrResumeDO selectByPhone(String phone) {
        return selectOne(HrResumeDO::getPhone, phone);
    }

}
