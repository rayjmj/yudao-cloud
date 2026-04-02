package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTrainingPlanDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrTrainingPlanMapper extends BaseMapperX<HrTrainingPlanDO> {
    default PageResult<HrTrainingPlanDO> selectPage(Integer pageNo, Integer pageSize, String name, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<HrTrainingPlanDO>()
                .likeIfPresent(HrTrainingPlanDO::getName, name)
                .eqIfPresent(HrTrainingPlanDO::getStatus, status)
                .orderByDesc(HrTrainingPlanDO::getId));
    }
}
