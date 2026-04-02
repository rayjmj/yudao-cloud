package cn.iocoder.yudao.module.erp.dal.mysql.production;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder.ErpWorkOrderPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpWorkOrderMapper extends BaseMapperX<ErpWorkOrderDO> {

    default ErpWorkOrderDO selectByWorkOrderNo(String workOrderNo) {
        return selectOne(ErpWorkOrderDO::getWorkOrderNo, workOrderNo);
    }

    default PageResult<ErpWorkOrderDO> selectPage(ErpWorkOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpWorkOrderDO>()
                .likeIfPresent(ErpWorkOrderDO::getWorkOrderNo, reqVO.getWorkOrderNo())
                .eqIfPresent(ErpWorkOrderDO::getProductId, reqVO.getProductId())
                .eqIfPresent(ErpWorkOrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ErpWorkOrderDO::getSourceType, reqVO.getSourceType())
                .geIfPresent(ErpWorkOrderDO::getPlanStartDate, reqVO.getPlanStartDate())
                .leIfPresent(ErpWorkOrderDO::getPlanEndDate, reqVO.getPlanEndDate())
                .orderByDesc(ErpWorkOrderDO::getId));
    }

}
