package cn.iocoder.yudao.module.aiquotient.dal.mysql.embedded;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo.AqEmbeddedPageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.embedded.AqEmbeddedAssistantDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 嵌入式助手 Mapper
 */
@Mapper
public interface AqEmbeddedAssistantMapper extends BaseMapperX<AqEmbeddedAssistantDO> {

    default PageResult<AqEmbeddedAssistantDO> selectPage(AqEmbeddedPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqEmbeddedAssistantDO>()
                .likeIfPresent(AqEmbeddedAssistantDO::getName, reqVO.getName())
                .eqIfPresent(AqEmbeddedAssistantDO::getStatus, reqVO.getStatus())
                .orderByDesc(AqEmbeddedAssistantDO::getId));
    }

    default List<AqEmbeddedAssistantDO> selectList() {
        return selectList(new LambdaQueryWrapperX<AqEmbeddedAssistantDO>()
                .orderByDesc(AqEmbeddedAssistantDO::getId));
    }

}
