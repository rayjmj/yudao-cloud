package cn.iocoder.yudao.module.system.dal.mysql.sign;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ElectronicSignRecordMapper extends BaseMapperX<ElectronicSignRecordDO> {

    default PageResult<ElectronicSignRecordDO> selectPage(PageParam pageParam, String bizType, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ElectronicSignRecordDO>()
                .eqIfPresent(ElectronicSignRecordDO::getBizType, bizType)
                .eqIfPresent(ElectronicSignRecordDO::getStatus, status)
                .orderByDesc(ElectronicSignRecordDO::getId));
    }

    default ElectronicSignRecordDO selectByBizTypeAndBizId(String bizType, Long bizId) {
        return selectOne(new LambdaQueryWrapperX<ElectronicSignRecordDO>()
                .eq(ElectronicSignRecordDO::getBizType, bizType)
                .eq(ElectronicSignRecordDO::getBizId, bizId));
    }

    default ElectronicSignRecordDO selectByFlowId(String flowId) {
        return selectOne(new LambdaQueryWrapperX<ElectronicSignRecordDO>()
                .eq(ElectronicSignRecordDO::getFlowId, flowId));
    }

}
