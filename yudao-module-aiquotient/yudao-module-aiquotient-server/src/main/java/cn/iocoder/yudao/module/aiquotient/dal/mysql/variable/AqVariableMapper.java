package cn.iocoder.yudao.module.aiquotient.dal.mysql.variable;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo.AqVariablePageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.variable.AqVariableDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 变量 Mapper
 */
@Mapper
public interface AqVariableMapper extends BaseMapperX<AqVariableDO> {

    default PageResult<AqVariableDO> selectPage(AqVariablePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqVariableDO>()
                .eqIfPresent(AqVariableDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(AqVariableDO::getName, reqVO.getName())
                .eqIfPresent(AqVariableDO::getStatus, reqVO.getStatus())
                .orderByDesc(AqVariableDO::getId));
    }

    default AqVariableDO selectByName(String name) {
        return selectOne(AqVariableDO::getName, name);
    }

    default List<AqVariableDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqVariableDO>()
                .eq(AqVariableDO::getDatasourceId, datasourceId)
                .eq(AqVariableDO::getStatus, 0)
                .orderByAsc(AqVariableDO::getId));
    }

}
