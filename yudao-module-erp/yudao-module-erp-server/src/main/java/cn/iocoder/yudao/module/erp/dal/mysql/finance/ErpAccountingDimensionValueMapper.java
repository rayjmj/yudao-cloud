package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountingDimensionValueDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpAccountingDimensionValueMapper extends BaseMapperX<ErpAccountingDimensionValueDO> {

    default PageResult<ErpAccountingDimensionValueDO> selectPage(PageParam pageParam, Long dimensionId, String value, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ErpAccountingDimensionValueDO>()
                .eqIfPresent(ErpAccountingDimensionValueDO::getDimensionId, dimensionId)
                .likeIfPresent(ErpAccountingDimensionValueDO::getValue, value)
                .eqIfPresent(ErpAccountingDimensionValueDO::getStatus, status)
                .orderByDesc(ErpAccountingDimensionValueDO::getId));
    }

    default List<ErpAccountingDimensionValueDO> selectListByDimensionId(Long dimensionId) {
        return selectList(new LambdaQueryWrapperX<ErpAccountingDimensionValueDO>()
                .eq(ErpAccountingDimensionValueDO::getDimensionId, dimensionId)
                .eq(ErpAccountingDimensionValueDO::getStatus, 0)
                .orderByAsc(ErpAccountingDimensionValueDO::getId));
    }

}
