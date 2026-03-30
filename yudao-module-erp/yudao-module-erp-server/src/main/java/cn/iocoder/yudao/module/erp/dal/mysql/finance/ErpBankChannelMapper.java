package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankChannelPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankChannelDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpBankChannelMapper extends BaseMapperX<ErpBankChannelDO> {

    default PageResult<ErpBankChannelDO> selectPage(ErpBankChannelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpBankChannelDO>()
                .likeIfPresent(ErpBankChannelDO::getName, reqVO.getName())
                .eqIfPresent(ErpBankChannelDO::getBankCode, reqVO.getBankCode())
                .eqIfPresent(ErpBankChannelDO::getChannelType, reqVO.getChannelType())
                .eqIfPresent(ErpBankChannelDO::getStatus, reqVO.getStatus())
                .orderByAsc(ErpBankChannelDO::getSort));
    }

    default List<ErpBankChannelDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<ErpBankChannelDO>()
                .eqIfPresent(ErpBankChannelDO::getStatus, status)
                .orderByAsc(ErpBankChannelDO::getSort));
    }

}
