package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrRecruitmentDemandDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrRecruitmentDemandMapper extends BaseMapperX<HrRecruitmentDemandDO> {
    default PageResult<HrRecruitmentDemandDO> selectPage(Integer pageNo, Integer pageSize, String positionName, Long deptId, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<HrRecruitmentDemandDO>()
                .likeIfPresent(HrRecruitmentDemandDO::getPositionName, positionName)
                .eqIfPresent(HrRecruitmentDemandDO::getDeptId, deptId)
                .eqIfPresent(HrRecruitmentDemandDO::getStatus, status)
                .orderByDesc(HrRecruitmentDemandDO::getId));
    }
}
