package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.balance.CrmBalanceRecordPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmBalanceRecordDO;

import java.util.Collection;
import java.util.List;

/**
 * CRM 余额流水 Service 接口
 *
 * @author qoder
 */
public interface CrmBalanceRecordService {

    /**
     * 获得余额流水
     *
     * @param id 编号
     * @return 余额流水
     */
    CrmBalanceRecordDO getBalanceRecord(Long id);

    /**
     * 获得余额流水列表
     *
     * @param ids 编号
     * @return 余额流水列表
     */
    List<CrmBalanceRecordDO> getBalanceRecordList(Collection<Long> ids);

    /**
     * 获得余额流水分页
     *
     * @param pageReqVO 分页查询
     * @return 余额流水分页
     */
    PageResult<CrmBalanceRecordDO> getBalanceRecordPage(CrmBalanceRecordPageReqVO pageReqVO);

    /**
     * 根据客户ID获取余额流水列表
     *
     * @param customerId 客户ID
     * @return 余额流水列表
     */
    List<CrmBalanceRecordDO> getBalanceRecordListByCustomerId(Long customerId);

}
