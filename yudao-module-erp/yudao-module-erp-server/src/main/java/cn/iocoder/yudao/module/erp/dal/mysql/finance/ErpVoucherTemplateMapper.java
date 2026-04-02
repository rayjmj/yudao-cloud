package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpVoucherTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpVoucherTemplateMapper extends BaseMapperX<ErpVoucherTemplateDO> {

    default ErpVoucherTemplateDO selectByBizType(String bizType) {
        return selectOne(ErpVoucherTemplateDO::getBizType, bizType);
    }

    default List<ErpVoucherTemplateDO> selectListByEnabled(Boolean enabled) {
        return selectList(ErpVoucherTemplateDO::getEnabled, enabled);
    }

}
