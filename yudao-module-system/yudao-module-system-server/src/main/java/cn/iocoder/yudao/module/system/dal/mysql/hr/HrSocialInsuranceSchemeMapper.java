package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrSocialInsuranceSchemeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrSocialInsuranceSchemeMapper extends BaseMapperX<HrSocialInsuranceSchemeDO> {
    default PageResult<HrSocialInsuranceSchemeDO> selectPage(Integer pageNo, Integer pageSize, String name, String city, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<HrSocialInsuranceSchemeDO>()
                .likeIfPresent(HrSocialInsuranceSchemeDO::getName, name)
                .likeIfPresent(HrSocialInsuranceSchemeDO::getCity, city)
                .eqIfPresent(HrSocialInsuranceSchemeDO::getStatus, status)
                .orderByDesc(HrSocialInsuranceSchemeDO::getId));
    }
}
