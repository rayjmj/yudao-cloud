package cn.iocoder.yudao.module.crm.service.dealer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPricePolicyPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPricePolicySaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerPricePolicyDO;
import cn.iocoder.yudao.module.crm.dal.mysql.dealer.CrmDealerPricePolicyMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.DEALER_PRICE_POLICY_NOT_EXISTS;

/**
 * CRM 经销商价格政策 Service 实现类
 *
 * @author yudao
 */
@Service
@Validated
public class CrmDealerPricePolicyServiceImpl implements CrmDealerPricePolicyService {

    @Resource
    private CrmDealerPricePolicyMapper dealerPricePolicyMapper;

    @Resource
    private CrmDealerService dealerService;

    @Override
    public Long createDealerPricePolicy(CrmDealerPricePolicySaveReqVO createReqVO) {
        // 校验经销商存在
        dealerService.getDealer(createReqVO.getDealerId());
        // 插入
        CrmDealerPricePolicyDO pricePolicyDO = BeanUtils.toBean(createReqVO, CrmDealerPricePolicyDO.class);
        dealerPricePolicyMapper.insert(pricePolicyDO);
        return pricePolicyDO.getId();
    }

    @Override
    public void updateDealerPricePolicy(CrmDealerPricePolicySaveReqVO updateReqVO) {
        // 校验存在
        validateDealerPricePolicyExists(updateReqVO.getId());
        // 校验经销商存在
        dealerService.getDealer(updateReqVO.getDealerId());
        // 更新
        CrmDealerPricePolicyDO updateObj = BeanUtils.toBean(updateReqVO, CrmDealerPricePolicyDO.class);
        dealerPricePolicyMapper.updateById(updateObj);
    }

    @Override
    public void deleteDealerPricePolicy(Long id) {
        // 校验存在
        validateDealerPricePolicyExists(id);
        // 删除
        dealerPricePolicyMapper.deleteById(id);
    }

    @Override
    public CrmDealerPricePolicyDO getDealerPricePolicy(Long id) {
        return dealerPricePolicyMapper.selectById(id);
    }

    @Override
    public PageResult<CrmDealerPricePolicyDO> getDealerPricePolicyPage(CrmDealerPricePolicyPageReqVO pageReqVO) {
        return dealerPricePolicyMapper.selectPage(pageReqVO, new LambdaQueryWrapperX<CrmDealerPricePolicyDO>()
                .eqIfPresent(CrmDealerPricePolicyDO::getDealerId, pageReqVO.getDealerId())
                .orderByDesc(CrmDealerPricePolicyDO::getId));
    }

    @Override
    public List<CrmDealerPricePolicyDO> getDealerPricePolicyListByDealerId(Long dealerId) {
        return dealerPricePolicyMapper.selectList(CrmDealerPricePolicyDO::getDealerId, dealerId);
    }

    @Override
    public BigDecimal getEffectivePrice(Long dealerId, Long productId, LocalDate date) {
        CrmDealerPricePolicyDO policy = dealerPricePolicyMapper.selectOne(
                new LambdaQueryWrapperX<CrmDealerPricePolicyDO>()
                        .eq(CrmDealerPricePolicyDO::getDealerId, dealerId)
                        .eq(CrmDealerPricePolicyDO::getProductId, productId)
                        .le(CrmDealerPricePolicyDO::getEffectiveDate, date)
                        .ge(CrmDealerPricePolicyDO::getExpiryDate, date)
                        .orderByDesc(CrmDealerPricePolicyDO::getId)
                        .last("LIMIT 1")
        );
        return policy != null ? policy.getDealerPrice() : null;
    }

    private CrmDealerPricePolicyDO validateDealerPricePolicyExists(Long id) {
        CrmDealerPricePolicyDO pricePolicy = dealerPricePolicyMapper.selectById(id);
        if (pricePolicy == null) {
            throw exception(DEALER_PRICE_POLICY_NOT_EXISTS);
        }
        return pricePolicy;
    }

}
