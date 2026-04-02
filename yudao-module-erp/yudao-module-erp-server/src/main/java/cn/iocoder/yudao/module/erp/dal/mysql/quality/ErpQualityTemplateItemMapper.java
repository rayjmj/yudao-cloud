package cn.iocoder.yudao.module.erp.dal.mysql.quality;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityTemplateItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpQualityTemplateItemMapper extends BaseMapperX<ErpQualityTemplateItemDO> {

    default List<ErpQualityTemplateItemDO> selectListByTemplateId(Long templateId) {
        return selectList(ErpQualityTemplateItemDO::getTemplateId, templateId);
    }

    default void deleteByTemplateId(Long templateId) {
        delete(ErpQualityTemplateItemDO::getTemplateId, templateId);
    }

}
