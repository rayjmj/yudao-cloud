package cn.iocoder.yudao.module.crm.dal.mysql.contract;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.contract.CrmContractAiReviewDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 合同 AI 审查记录 Mapper
 */
@Mapper
public interface CrmContractAiReviewMapper extends BaseMapperX<CrmContractAiReviewDO> {

    default List<CrmContractAiReviewDO> selectListByContractId(Long contractId) {
        return selectList(new LambdaQueryWrapperX<CrmContractAiReviewDO>()
                .eq(CrmContractAiReviewDO::getContractId, contractId)
                .orderByDesc(CrmContractAiReviewDO::getCreateTime));
    }

    default List<CrmContractAiReviewDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<CrmContractAiReviewDO>()
                .eq(CrmContractAiReviewDO::getUserId, userId)
                .orderByDesc(CrmContractAiReviewDO::getCreateTime)
                .last("LIMIT 50")); // 最近 50 条
    }

}
