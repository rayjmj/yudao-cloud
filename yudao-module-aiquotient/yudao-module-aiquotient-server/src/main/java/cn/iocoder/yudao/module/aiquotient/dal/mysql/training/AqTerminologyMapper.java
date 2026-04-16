package cn.iocoder.yudao.module.aiquotient.dal.mysql.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTerminologyPageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTerminologyDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 业务术语 Mapper
 */
@Mapper
public interface AqTerminologyMapper extends BaseMapperX<AqTerminologyDO> {

    default PageResult<AqTerminologyDO> selectPage(AqTerminologyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqTerminologyDO>()
                .eqIfPresent(AqTerminologyDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(AqTerminologyDO::getTerm, reqVO.getTerm())
                .eqIfPresent(AqTerminologyDO::getStatus, reqVO.getStatus())
                .orderByDesc(AqTerminologyDO::getId));
    }

    default List<AqTerminologyDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqTerminologyDO>()
                .eq(AqTerminologyDO::getDatasourceId, datasourceId)
                .eq(AqTerminologyDO::getStatus, 0));
    }

}
