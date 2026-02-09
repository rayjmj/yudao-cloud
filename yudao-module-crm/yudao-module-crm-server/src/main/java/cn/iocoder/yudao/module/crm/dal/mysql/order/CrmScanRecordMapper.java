package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.scan.CrmScanRecordPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmScanRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 扫码记录 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmScanRecordMapper extends BaseMapperX<CrmScanRecordDO> {

    default PageResult<CrmScanRecordDO> selectPage(CrmScanRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmScanRecordDO>()
                .likeIfPresent(CrmScanRecordDO::getRecordNo, reqVO.getRecordNo())
                .eqIfPresent(CrmScanRecordDO::getRecordStatus, reqVO.getRecordStatus())
                .likeIfPresent(CrmScanRecordDO::getOutboundChannel, reqVO.getOutboundChannel())
                .eqIfPresent(CrmScanRecordDO::getProductId, reqVO.getProductId())
                .likeIfPresent(CrmScanRecordDO::getProductName, reqVO.getProductName())
                .eqIfPresent(CrmScanRecordDO::getScanType, reqVO.getScanType())
                .betweenIfPresent(CrmScanRecordDO::getScanDate, reqVO.getScanDate())
                .betweenIfPresent(CrmScanRecordDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmScanRecordDO::getId));
    }

    default List<CrmScanRecordDO> selectListByProductId(Long productId) {
        return selectList(CrmScanRecordDO::getProductId, productId);
    }

}
