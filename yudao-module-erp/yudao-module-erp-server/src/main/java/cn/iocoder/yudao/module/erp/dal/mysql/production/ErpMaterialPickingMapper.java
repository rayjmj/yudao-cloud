package cn.iocoder.yudao.module.erp.dal.mysql.production;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking.ErpMaterialPickingPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpMaterialPickingMapper extends BaseMapperX<ErpMaterialPickingDO> {

    default ErpMaterialPickingDO selectByPickingNo(String pickingNo) {
        return selectOne(ErpMaterialPickingDO::getPickingNo, pickingNo);
    }

    default PageResult<ErpMaterialPickingDO> selectPage(ErpMaterialPickingPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpMaterialPickingDO>()
                .likeIfPresent(ErpMaterialPickingDO::getPickingNo, reqVO.getPickingNo())
                .eqIfPresent(ErpMaterialPickingDO::getWorkOrderId, reqVO.getWorkOrderId())
                .eqIfPresent(ErpMaterialPickingDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpMaterialPickingDO::getId));
    }

    default java.util.List<ErpMaterialPickingDO> selectListByWorkOrderIdAndStatus(Long workOrderId, Integer status) {
        return selectList(new LambdaQueryWrapperX<ErpMaterialPickingDO>()
                .eq(ErpMaterialPickingDO::getWorkOrderId, workOrderId)
                .eq(ErpMaterialPickingDO::getStatus, status));
    }

}
