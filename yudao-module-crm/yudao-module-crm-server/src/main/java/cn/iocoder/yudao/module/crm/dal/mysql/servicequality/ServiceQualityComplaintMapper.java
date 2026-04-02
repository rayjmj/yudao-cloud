package cn.iocoder.yudao.module.crm.dal.mysql.servicequality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceQualityComplaintPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.servicequality.ServiceQualityComplaintDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ServiceQualityComplaintMapper extends BaseMapperX<ServiceQualityComplaintDO> {

    default PageResult<ServiceQualityComplaintDO> selectPage(ServiceQualityComplaintPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ServiceQualityComplaintDO>()
                .likeIfPresent(ServiceQualityComplaintDO::getComplaintNo, reqVO.getComplaintNo())
                .eqIfPresent(ServiceQualityComplaintDO::getSourceType, reqVO.getSourceType())
                .eqIfPresent(ServiceQualityComplaintDO::getComplaintType, reqVO.getComplaintType())
                .eqIfPresent(ServiceQualityComplaintDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ServiceQualityComplaintDO::getProductId, reqVO.getProductId())
                .orderByDesc(ServiceQualityComplaintDO::getId));
    }

}
