package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceBookDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpFinanceBookMapper extends BaseMapperX<ErpFinanceBookDO> {

    default PageResult<ErpFinanceBookDO> selectPage(PageParam pageParam, String name, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ErpFinanceBookDO>()
                .likeIfPresent(ErpFinanceBookDO::getName, name)
                .eqIfPresent(ErpFinanceBookDO::getStatus, status)
                .orderByDesc(ErpFinanceBookDO::getId));
    }

    default List<ErpFinanceBookDO> selectSimpleList() {
        return selectList(new LambdaQueryWrapperX<ErpFinanceBookDO>()
                .eq(ErpFinanceBookDO::getStatus, 0)
                .orderByAsc(ErpFinanceBookDO::getId));
    }

}
