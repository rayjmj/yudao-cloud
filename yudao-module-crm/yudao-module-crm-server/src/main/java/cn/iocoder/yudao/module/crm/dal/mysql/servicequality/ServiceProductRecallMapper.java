package cn.iocoder.yudao.module.crm.dal.mysql.servicequality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceProductRecallPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.servicequality.ServiceProductRecallDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ServiceProductRecallMapper extends BaseMapperX<ServiceProductRecallDO> {

    default PageResult<ServiceProductRecallDO> selectPage(ServiceProductRecallPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ServiceProductRecallDO>()
                .likeIfPresent(ServiceProductRecallDO::getRecallNo, reqVO.getRecallNo())
                .eqIfPresent(ServiceProductRecallDO::getProductId, reqVO.getProductId())
                .eqIfPresent(ServiceProductRecallDO::getStatus, reqVO.getStatus())
                .orderByDesc(ServiceProductRecallDO::getId));
    }

}
