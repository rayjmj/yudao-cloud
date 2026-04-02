package cn.iocoder.yudao.module.system.dal.mysql.sign;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRetryDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ElectronicSignRetryMapper extends BaseMapperX<ElectronicSignRetryDO> {

    default List<ElectronicSignRetryDO> selectPendingList() {
        return selectList(new LambdaQueryWrapperX<ElectronicSignRetryDO>()
                .eq(ElectronicSignRetryDO::getStatus, 0)
                .le(ElectronicSignRetryDO::getNextRetryTime, LocalDateTime.now())
                .orderByAsc(ElectronicSignRetryDO::getNextRetryTime));
    }

}
