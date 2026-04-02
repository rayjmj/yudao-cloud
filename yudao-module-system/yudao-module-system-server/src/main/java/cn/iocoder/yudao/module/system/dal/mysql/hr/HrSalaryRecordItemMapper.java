package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrSalaryRecordItemDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface HrSalaryRecordItemMapper extends BaseMapperX<HrSalaryRecordItemDO> {
    default List<HrSalaryRecordItemDO> selectListByRecordId(Long recordId) {
        return selectList(HrSalaryRecordItemDO::getRecordId, recordId);
    }
    default void deleteByRecordId(Long recordId) {
        delete(HrSalaryRecordItemDO::getRecordId, recordId);
    }

    /**
     * 查询指定员工在某年度的所有工资明细（用于累计预扣法个税计算）
     * 通过子查询关联 hr_salary_record 表按 salary_month 年份过滤
     */
    default List<HrSalaryRecordItemDO> selectByEmployeeAndYear(Long employeeId, String year) {
        return selectList(new LambdaQueryWrapperX<HrSalaryRecordItemDO>()
                .eq(HrSalaryRecordItemDO::getEmployeeId, employeeId)
                .inSql(HrSalaryRecordItemDO::getRecordId,
                        "SELECT id FROM hr_salary_record WHERE salary_month LIKE '" + year + "%'")
                .orderByAsc(HrSalaryRecordItemDO::getId));
    }
}
