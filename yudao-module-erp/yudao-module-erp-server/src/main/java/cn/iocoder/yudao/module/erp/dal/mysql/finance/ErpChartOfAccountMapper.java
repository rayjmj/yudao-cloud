package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpChartOfAccountMapper extends BaseMapperX<ErpChartOfAccountDO> {

    default ErpChartOfAccountDO selectByAccountCode(String accountCode) {
        return selectOne(ErpChartOfAccountDO::getAccountCode, accountCode);
    }

    default List<ErpChartOfAccountDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<ErpChartOfAccountDO>()
                .eq(ErpChartOfAccountDO::getParentId, parentId)
                .orderByAsc(ErpChartOfAccountDO::getAccountCode));
    }

    default List<ErpChartOfAccountDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<ErpChartOfAccountDO>()
                .eqIfPresent(ErpChartOfAccountDO::getStatus, status)
                .orderByAsc(ErpChartOfAccountDO::getAccountCode));
    }

    default List<ErpChartOfAccountDO> selectListByRootType(Integer rootType) {
        return selectList(new LambdaQueryWrapperX<ErpChartOfAccountDO>()
                .eq(ErpChartOfAccountDO::getRootType, rootType)
                .orderByAsc(ErpChartOfAccountDO::getAccountCode));
    }

    default long selectCountByParentId(Long parentId) {
        return selectCount(ErpChartOfAccountDO::getParentId, parentId);
    }

}
