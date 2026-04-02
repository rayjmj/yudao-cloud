package cn.iocoder.yudao.module.erp.dal.mysql.quality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityInspectionPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityInspectionDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpQualityInspectionMapper extends BaseMapperX<ErpQualityInspectionDO> {

    default PageResult<ErpQualityInspectionDO> selectPage(ErpQualityInspectionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpQualityInspectionDO>()
                .likeIfPresent(ErpQualityInspectionDO::getInspectionNo, reqVO.getInspectionNo())
                .eqIfPresent(ErpQualityInspectionDO::getInspectionType, reqVO.getInspectionType())
                .eqIfPresent(ErpQualityInspectionDO::getResult, reqVO.getResult())
                .eqIfPresent(ErpQualityInspectionDO::getProductId, reqVO.getProductId())
                .orderByDesc(ErpQualityInspectionDO::getId));
    }

}
