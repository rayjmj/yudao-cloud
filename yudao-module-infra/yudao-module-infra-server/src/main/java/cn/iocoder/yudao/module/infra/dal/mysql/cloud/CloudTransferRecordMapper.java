package cn.iocoder.yudao.module.infra.dal.mysql.cloud;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer.CloudTransferRecordPageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudTransferRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 云盘传输记录 Mapper
 */
@Mapper
public interface CloudTransferRecordMapper extends BaseMapperX<CloudTransferRecordDO> {

    default PageResult<CloudTransferRecordDO> selectPage(CloudTransferRecordPageReqVO reqVO, Long userId) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CloudTransferRecordDO>()
                .eq(CloudTransferRecordDO::getCreator, String.valueOf(userId))
                .eqIfPresent(CloudTransferRecordDO::getType, reqVO.getType())
                .eqIfPresent(CloudTransferRecordDO::getStatus, reqVO.getStatus())
                .likeIfPresent(CloudTransferRecordDO::getFileName, reqVO.getFileName())
                .orderByDesc(CloudTransferRecordDO::getId));
    }

    default void deleteByCreator(Long userId, Integer type) {
        delete(new LambdaQueryWrapperX<CloudTransferRecordDO>()
                .eq(CloudTransferRecordDO::getCreator, String.valueOf(userId))
                .eqIfPresent(CloudTransferRecordDO::getType, type));
    }

    default void deleteByIdsAndCreator(List<Long> ids, Long userId) {
        delete(new LambdaQueryWrapperX<CloudTransferRecordDO>()
                .in(CloudTransferRecordDO::getId, ids)
                .eq(CloudTransferRecordDO::getCreator, String.valueOf(userId)));
    }

}
