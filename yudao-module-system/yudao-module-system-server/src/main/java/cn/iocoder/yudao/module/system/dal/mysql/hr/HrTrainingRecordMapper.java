package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTrainingRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrTrainingRecordMapper extends BaseMapperX<HrTrainingRecordDO> {
    default PageResult<HrTrainingRecordDO> selectPage(Integer pageNo, Integer pageSize, Long courseId, Long employeeId) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<HrTrainingRecordDO>()
                .eqIfPresent(HrTrainingRecordDO::getCourseId, courseId)
                .eqIfPresent(HrTrainingRecordDO::getEmployeeId, employeeId)
                .orderByDesc(HrTrainingRecordDO::getId));
    }
}
