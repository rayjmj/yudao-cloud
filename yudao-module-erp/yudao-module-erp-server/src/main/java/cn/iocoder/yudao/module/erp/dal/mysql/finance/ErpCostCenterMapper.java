package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpCostCenterDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpCostCenterMapper extends BaseMapperX<ErpCostCenterDO> {

    default List<ErpCostCenterDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<ErpCostCenterDO>()
                .eqIfPresent(ErpCostCenterDO::getStatus, status)
                .orderByAsc(ErpCostCenterDO::getSort));
    }

    default ErpCostCenterDO selectByCode(String code) {
        return selectOne(ErpCostCenterDO::getCode, code);
    }

    default long selectCountByParentId(Long parentId) {
        return selectCount(ErpCostCenterDO::getParentId, parentId);
    }

}
