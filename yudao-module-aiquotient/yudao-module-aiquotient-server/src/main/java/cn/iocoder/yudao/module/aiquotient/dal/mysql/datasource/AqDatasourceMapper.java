package cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourcePageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 智能问数 数据源 Mapper
 */
@Mapper
public interface AqDatasourceMapper extends BaseMapperX<AqDatasourceDO> {

    default PageResult<AqDatasourceDO> selectPage(AqDatasourcePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqDatasourceDO>()
                .likeIfPresent(AqDatasourceDO::getName, reqVO.getName())
                .eqIfPresent(AqDatasourceDO::getType, reqVO.getType())
                .eqIfPresent(AqDatasourceDO::getStatus, reqVO.getStatus())
                .orderByDesc(AqDatasourceDO::getId));
    }

    default AqDatasourceDO selectByName(String name) {
        return selectOne(AqDatasourceDO::getName, name);
    }

}
