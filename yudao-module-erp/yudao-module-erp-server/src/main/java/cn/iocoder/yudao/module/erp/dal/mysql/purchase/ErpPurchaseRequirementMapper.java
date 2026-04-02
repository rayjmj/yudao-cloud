package cn.iocoder.yudao.module.erp.dal.mysql.purchase;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseRequirementDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpPurchaseRequirementMapper extends BaseMapperX<ErpPurchaseRequirementDO> {

    default List<ErpPurchaseRequirementDO> selectPendingList() {
        return selectList(new LambdaQueryWrapperX<ErpPurchaseRequirementDO>()
                .eq(ErpPurchaseRequirementDO::getStatus, 0)
                .orderByAsc(ErpPurchaseRequirementDO::getRequiredDate));
    }

}
