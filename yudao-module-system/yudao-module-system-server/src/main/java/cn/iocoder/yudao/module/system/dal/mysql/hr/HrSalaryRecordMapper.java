package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrSalaryRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrSalaryRecordMapper extends BaseMapperX<HrSalaryRecordDO> {
    default PageResult<HrSalaryRecordDO> selectPage(Integer pageNo, Integer pageSize, String salaryMonth, Long deptId, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<HrSalaryRecordDO>()
                .eqIfPresent(HrSalaryRecordDO::getSalaryMonth, salaryMonth)
                .eqIfPresent(HrSalaryRecordDO::getDeptId, deptId)
                .eqIfPresent(HrSalaryRecordDO::getStatus, status)
                .orderByDesc(HrSalaryRecordDO::getId));
    }
}
