package cn.iocoder.yudao.module.erp.service.sale;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpDeliveryConfirmationDO;

public interface ErpDeliveryConfirmationService {

    /**
     * 根据出库单创建签收待确认记录
     */
    Long createConfirmation(Long saleOutId, Long customerId, Integer creditTermDays);

    /**
     * H5签收确认（凭token）
     */
    void confirmByToken(String token, String signerName, String signerPhone, String photoUrls);

    /**
     * 销售代确认签收
     */
    void confirmBySales(Long id, String signerName);

    ErpDeliveryConfirmationDO getConfirmation(Long id);

    ErpDeliveryConfirmationDO getConfirmationByToken(String token);

    PageResult<ErpDeliveryConfirmationDO> getConfirmationPage(PageParam pageParam, Long customerId, Integer status);
}
