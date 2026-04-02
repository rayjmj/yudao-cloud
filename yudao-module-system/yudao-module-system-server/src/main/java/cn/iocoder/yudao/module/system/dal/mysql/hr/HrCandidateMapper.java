package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrCandidateDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrCandidateMapper extends BaseMapperX<HrCandidateDO> {
    default PageResult<HrCandidateDO> selectPage(Integer pageNo, Integer pageSize, String name, Long demandId, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<HrCandidateDO>()
                .likeIfPresent(HrCandidateDO::getName, name)
                .eqIfPresent(HrCandidateDO::getDemandId, demandId)
                .eqIfPresent(HrCandidateDO::getStatus, status)
                .orderByDesc(HrCandidateDO::getId));
    }
}
