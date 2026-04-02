package cn.iocoder.yudao.module.erp.dal.mysql.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch.ErpProductBatchPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpProductBatchDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpProductBatchMapper extends BaseMapperX<ErpProductBatchDO> {

    default PageResult<ErpProductBatchDO> selectPage(ErpProductBatchPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpProductBatchDO>()
                .likeIfPresent(ErpProductBatchDO::getBatchNo, reqVO.getBatchNo())
                .eqIfPresent(ErpProductBatchDO::getProductId, reqVO.getProductId())
                .eqIfPresent(ErpProductBatchDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpProductBatchDO::getId));
    }

    default ErpProductBatchDO selectByBatchNo(String batchNo) {
        return selectOne(ErpProductBatchDO::getBatchNo, batchNo);
    }

    default List<ErpProductBatchDO> selectListByProductId(Long productId) {
        return selectList(ErpProductBatchDO::getProductId, productId);
    }

    /**
     * 查询指定产品可用批次列表（FIFO：按有效期升序）
     */
    default List<ErpProductBatchDO> selectAvailableBatchesFifo(Long productId) {
        return selectList(new LambdaQueryWrapperX<ErpProductBatchDO>()
                .eq(ErpProductBatchDO::getProductId, productId)
                .eq(ErpProductBatchDO::getStatus, 0) // 正常状态
                .gt(ErpProductBatchDO::getRemainCount, 0) // 有剩余
                .orderByAsc(ErpProductBatchDO::getExpiryDate) // FIFO: 先到期先出
                .orderByAsc(ErpProductBatchDO::getId));
    }

    /**
     * 查询即将过期的批次（用于预警）
     */
    default List<ErpProductBatchDO> selectExpiringBatches(java.time.LocalDate beforeDate) {
        return selectList(new LambdaQueryWrapperX<ErpProductBatchDO>()
                .eq(ErpProductBatchDO::getStatus, 0)
                .gt(ErpProductBatchDO::getRemainCount, 0)
                .le(ErpProductBatchDO::getExpiryDate, beforeDate)
                .ge(ErpProductBatchDO::getExpiryDate, java.time.LocalDate.now())
                .orderByAsc(ErpProductBatchDO::getExpiryDate));
    }

}
