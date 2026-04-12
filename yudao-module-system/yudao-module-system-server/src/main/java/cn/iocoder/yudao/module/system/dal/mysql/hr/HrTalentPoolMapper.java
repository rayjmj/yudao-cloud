package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTalentPoolDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrTalentPoolMapper extends BaseMapperX<HrTalentPoolDO> {

    default List<HrTalentPoolDO> selectListOrderBySort() {
        return selectList(new LambdaQueryWrapperX<HrTalentPoolDO>()
                .orderByAsc(HrTalentPoolDO::getSort));
    }

    default List<HrTalentPoolDO> selectByParentId(Long parentId) {
        return selectList(HrTalentPoolDO::getParentId, parentId);
    }

}
