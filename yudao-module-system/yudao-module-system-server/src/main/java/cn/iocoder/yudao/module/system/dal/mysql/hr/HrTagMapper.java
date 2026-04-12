package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTagDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrTagMapper extends BaseMapperX<HrTagDO> {

    default List<HrTagDO> selectListOrderBySort() {
        return selectList(new LambdaQueryWrapperX<HrTagDO>()
                .orderByAsc(HrTagDO::getSort));
    }

}
