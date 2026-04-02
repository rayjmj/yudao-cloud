package cn.iocoder.yudao.module.erp.dal.mysql.quality;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityInspectionItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpQualityInspectionItemMapper extends BaseMapperX<ErpQualityInspectionItemDO> {

    default List<ErpQualityInspectionItemDO> selectListByInspectionId(Long inspectionId) {
        return selectList(ErpQualityInspectionItemDO::getInspectionId, inspectionId);
    }

    default void deleteByInspectionId(Long inspectionId) {
        delete(ErpQualityInspectionItemDO::getInspectionId, inspectionId);
    }

}
