package cn.iocoder.yudao.module.aiquotient.dal.mysql.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTrainingPageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTrainingDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 训练样例 Mapper
 */
@Mapper
public interface AqTrainingMapper extends BaseMapperX<AqTrainingDO> {

    default PageResult<AqTrainingDO> selectPage(AqTrainingPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqTrainingDO>()
                .eqIfPresent(AqTrainingDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(AqTrainingDO::getQuestion, reqVO.getQuestion())
                .eqIfPresent(AqTrainingDO::getStatus, reqVO.getStatus())
                .orderByDesc(AqTrainingDO::getId));
    }

    default List<AqTrainingDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqTrainingDO>()
                .eq(AqTrainingDO::getDatasourceId, datasourceId)
                .eq(AqTrainingDO::getStatus, 0)
                .orderByDesc(AqTrainingDO::getId));
    }

}
