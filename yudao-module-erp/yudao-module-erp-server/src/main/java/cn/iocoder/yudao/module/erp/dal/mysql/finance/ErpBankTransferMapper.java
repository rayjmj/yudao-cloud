package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankTransferPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankTransferDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpBankTransferMapper extends BaseMapperX<ErpBankTransferDO> {

    default PageResult<ErpBankTransferDO> selectPage(ErpBankTransferPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpBankTransferDO>()
                .likeIfPresent(ErpBankTransferDO::getNo, reqVO.getNo())
                .eqIfPresent(ErpBankTransferDO::getChannelId, reqVO.getChannelId())
                .eqIfPresent(ErpBankTransferDO::getBankAccountId, reqVO.getBankAccountId())
                .eqIfPresent(ErpBankTransferDO::getTransferType, reqVO.getTransferType())
                .eqIfPresent(ErpBankTransferDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpBankTransferDO::getId));
    }

    default ErpBankTransferDO selectByNo(String no) {
        return selectOne(new LambdaQueryWrapperX<ErpBankTransferDO>()
                .eq(ErpBankTransferDO::getNo, no));
    }

}
