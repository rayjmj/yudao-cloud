package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankAccountDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpBankAccountMapper extends BaseMapperX<ErpBankAccountDO> {

    default PageResult<ErpBankAccountDO> selectPage(ErpBankAccountPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpBankAccountDO>()
                .likeIfPresent(ErpBankAccountDO::getBankAccountName, reqVO.getBankAccountName())
                .eqIfPresent(ErpBankAccountDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpBankAccountDO::getId));
    }

    default ErpBankAccountDO selectByBankAccountNo(String bankAccountNo) {
        return selectOne(new LambdaQueryWrapperX<ErpBankAccountDO>()
                .eq(ErpBankAccountDO::getBankAccountNo, bankAccountNo));
    }

    default List<ErpBankAccountDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<ErpBankAccountDO>()
                .eqIfPresent(ErpBankAccountDO::getStatus, status));
    }

    default List<ErpBankAccountDO> selectListByChannelId(Long channelId) {
        return selectList(new LambdaQueryWrapperX<ErpBankAccountDO>()
                .eq(ErpBankAccountDO::getChannelId, channelId));
    }

    default ErpBankAccountDO selectByAccountId(Long accountId) {
        return selectOne(new LambdaQueryWrapperX<ErpBankAccountDO>()
                .eq(ErpBankAccountDO::getAccountId, accountId));
    }

}
