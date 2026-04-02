package cn.iocoder.yudao.module.crm.service.dealer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPricePolicyPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPricePolicySaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerPricePolicyDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * CRM 经销商价格政策 Service 接口
 *
 * @author yudao
 */
public interface CrmDealerPricePolicyService {

    /**
     * 创建经销商价格政策
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDealerPricePolicy(@Valid CrmDealerPricePolicySaveReqVO createReqVO);

    /**
     * 更新经销商价格政策
     *
     * @param updateReqVO 更新信息
     */
    void updateDealerPricePolicy(@Valid CrmDealerPricePolicySaveReqVO updateReqVO);

    /**
     * 删除经销商价格政策
     *
     * @param id 编号
     */
    void deleteDealerPricePolicy(Long id);

    /**
     * 获得经销商价格政策
     *
     * @param id 编号
     * @return 经销商价格政策
     */
    CrmDealerPricePolicyDO getDealerPricePolicy(Long id);

    /**
     * 获得经销商价格政策分页
     *
     * @param pageReqVO 分页查询
     * @return 经销商价格政策分页
     */
    PageResult<CrmDealerPricePolicyDO> getDealerPricePolicyPage(CrmDealerPricePolicyPageReqVO pageReqVO);

    /**
     * 获得指定经销商的价格政策列表
     *
     * @param dealerId 经销商编号
     * @return 价格政策列表
     */
    List<CrmDealerPricePolicyDO> getDealerPricePolicyListByDealerId(Long dealerId);

}
