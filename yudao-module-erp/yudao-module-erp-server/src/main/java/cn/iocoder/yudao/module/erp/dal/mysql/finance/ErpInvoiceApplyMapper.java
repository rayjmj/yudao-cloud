package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoiceApplyPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceApplyDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpInvoiceApplyMapper extends BaseMapperX<ErpInvoiceApplyDO> {

    default PageResult<ErpInvoiceApplyDO> selectPage(ErpInvoiceApplyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpInvoiceApplyDO>()
                .likeIfPresent(ErpInvoiceApplyDO::getApplyNo, reqVO.getApplyNo())
                .eqIfPresent(ErpInvoiceApplyDO::getApplyType, reqVO.getApplyType())
                .eqIfPresent(ErpInvoiceApplyDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpInvoiceApplyDO::getId));
    }
}
