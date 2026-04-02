package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrSalaryStructureDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrSalaryStructureMapper extends BaseMapperX<HrSalaryStructureDO> {
    default PageResult<HrSalaryStructureDO> selectPage(Integer pageNo, Integer pageSize, String name, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<HrSalaryStructureDO>()
                .likeIfPresent(HrSalaryStructureDO::getName, name)
                .eqIfPresent(HrSalaryStructureDO::getStatus, status)
                .orderByDesc(HrSalaryStructureDO::getId));
    }
}
