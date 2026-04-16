package cn.iocoder.yudao.module.aiquotient.dal.mysql.permission;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo.AqPermissionPageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.permission.AqPermissionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 权限规则 Mapper
 */
@Mapper
public interface AqPermissionMapper extends BaseMapperX<AqPermissionDO> {

    default PageResult<AqPermissionDO> selectPage(AqPermissionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqPermissionDO>()
                .eqIfPresent(AqPermissionDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(AqPermissionDO::getName, reqVO.getName())
                .eqIfPresent(AqPermissionDO::getType, reqVO.getType())
                .eqIfPresent(AqPermissionDO::getStatus, reqVO.getStatus())
                .orderByDesc(AqPermissionDO::getId));
    }

    default List<AqPermissionDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqPermissionDO>()
                .eq(AqPermissionDO::getDatasourceId, datasourceId)
                .eq(AqPermissionDO::getStatus, 0));
    }

}
