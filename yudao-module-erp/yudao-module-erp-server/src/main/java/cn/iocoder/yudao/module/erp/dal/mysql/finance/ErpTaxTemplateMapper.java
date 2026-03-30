package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpTaxTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpTaxTemplateMapper extends BaseMapperX<ErpTaxTemplateDO> {

    default PageResult<ErpTaxTemplateDO> selectPage(PageParam pageParam, String name, String type, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ErpTaxTemplateDO>()
                .likeIfPresent(ErpTaxTemplateDO::getName, name)
                .eqIfPresent(ErpTaxTemplateDO::getType, type)
                .eqIfPresent(ErpTaxTemplateDO::getStatus, status)
                .orderByDesc(ErpTaxTemplateDO::getId));
    }

    default List<ErpTaxTemplateDO> selectSimpleList() {
        return selectList(new LambdaQueryWrapperX<ErpTaxTemplateDO>()
                .eq(ErpTaxTemplateDO::getStatus, 0)
                .orderByAsc(ErpTaxTemplateDO::getId));
    }

}
