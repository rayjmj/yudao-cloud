package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTrainingCourseDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface HrTrainingCourseMapper extends BaseMapperX<HrTrainingCourseDO> {
    default List<HrTrainingCourseDO> selectListByPlanId(Long planId) {
        return selectList(HrTrainingCourseDO::getPlanId, planId);
    }
    default void deleteByPlanId(Long planId) {
        delete(HrTrainingCourseDO::getPlanId, planId);
    }
}
