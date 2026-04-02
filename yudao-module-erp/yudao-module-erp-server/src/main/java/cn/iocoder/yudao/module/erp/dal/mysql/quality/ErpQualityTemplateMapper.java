package cn.iocoder.yudao.module.erp.dal.mysql.quality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityTemplatePageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityTemplateDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpQualityTemplateMapper extends BaseMapperX<ErpQualityTemplateDO> {

    default PageResult<ErpQualityTemplateDO> selectPage(ErpQualityTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpQualityTemplateDO>()
                .likeIfPresent(ErpQualityTemplateDO::getName, reqVO.getName())
                .eqIfPresent(ErpQualityTemplateDO::getInspectionType, reqVO.getInspectionType())
                .eqIfPresent(ErpQualityTemplateDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpQualityTemplateDO::getId));
    }

}
