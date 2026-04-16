package cn.iocoder.yudao.module.aiquotient.dal.mysql.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqCustomPromptPageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqCustomPromptDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 自定义提示词 Mapper
 */
@Mapper
public interface AqCustomPromptMapper extends BaseMapperX<AqCustomPromptDO> {

    default PageResult<AqCustomPromptDO> selectPage(AqCustomPromptPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqCustomPromptDO>()
                .eqIfPresent(AqCustomPromptDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(AqCustomPromptDO::getName, reqVO.getName())
                .eqIfPresent(AqCustomPromptDO::getType, reqVO.getType())
                .eqIfPresent(AqCustomPromptDO::getStatus, reqVO.getStatus())
                .orderByDesc(AqCustomPromptDO::getId));
    }

    default List<AqCustomPromptDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqCustomPromptDO>()
                .eq(AqCustomPromptDO::getDatasourceId, datasourceId)
                .eq(AqCustomPromptDO::getStatus, 0)
                .orderByDesc(AqCustomPromptDO::getId));
    }

}
