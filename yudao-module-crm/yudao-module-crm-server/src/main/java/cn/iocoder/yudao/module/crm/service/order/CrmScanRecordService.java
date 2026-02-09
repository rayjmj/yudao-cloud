package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.scan.CrmScanRecordPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmScanRecordDO;

import java.util.Collection;
import java.util.List;

/**
 * CRM 扫码记录 Service 接口
 *
 * @author qoder
 */
public interface CrmScanRecordService {

    /**
     * 获得扫码记录
     *
     * @param id 编号
     * @return 扫码记录
     */
    CrmScanRecordDO getScanRecord(Long id);

    /**
     * 获得扫码记录列表
     *
     * @param ids 编号
     * @return 扫码记录列表
     */
    List<CrmScanRecordDO> getScanRecordList(Collection<Long> ids);

    /**
     * 获得扫码记录分页
     *
     * @param pageReqVO 分页查询
     * @return 扫码记录分页
     */
    PageResult<CrmScanRecordDO> getScanRecordPage(CrmScanRecordPageReqVO pageReqVO);

    /**
     * 根据产品ID获取扫码记录列表
     *
     * @param productId 产品ID
     * @return 扫码记录列表
     */
    List<CrmScanRecordDO> getScanRecordListByProductId(Long productId);

}
