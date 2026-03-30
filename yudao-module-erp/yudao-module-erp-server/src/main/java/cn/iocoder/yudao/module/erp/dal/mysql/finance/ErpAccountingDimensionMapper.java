package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountingDimensionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpAccountingDimensionMapper extends BaseMapperX<ErpAccountingDimensionDO> {

    default PageResult<ErpAccountingDimensionDO> selectPage(PageParam pageParam, String name, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ErpAccountingDimensionDO>()
                .likeIfPresent(ErpAccountingDimensionDO::getName, name)
                .eqIfPresent(ErpAccountingDimensionDO::getStatus, status)
                .orderByDesc(ErpAccountingDimensionDO::getId));
    }

    default List<ErpAccountingDimensionDO> selectSimpleList() {
        return selectList(new LambdaQueryWrapperX<ErpAccountingDimensionDO>()
                .eq(ErpAccountingDimensionDO::getStatus, 0)
                .orderByAsc(ErpAccountingDimensionDO::getId));
    }

}
