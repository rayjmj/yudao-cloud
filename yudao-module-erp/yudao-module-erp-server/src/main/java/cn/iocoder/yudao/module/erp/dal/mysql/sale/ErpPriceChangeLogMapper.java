package cn.iocoder.yudao.module.erp.dal.mysql.sale;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpPriceChangeLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpPriceChangeLogMapper extends BaseMapperX<ErpPriceChangeLogDO> {

    default PageResult<ErpPriceChangeLogDO> selectPageByProductPriceId(Long productPriceId, int pageNo, int pageSize) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<ErpPriceChangeLogDO>()
                .eq(ErpPriceChangeLogDO::getProductPriceId, productPriceId)
                .orderByDesc(ErpPriceChangeLogDO::getId));
    }

}
