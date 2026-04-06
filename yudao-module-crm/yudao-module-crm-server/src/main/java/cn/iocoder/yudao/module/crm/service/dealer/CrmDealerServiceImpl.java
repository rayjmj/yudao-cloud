package cn.iocoder.yudao.module.crm.service.dealer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerDO;
import cn.iocoder.yudao.module.crm.dal.mysql.dealer.CrmDealerMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Arrays;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.DEALER_NOT_EXISTS;

@Service
@Validated
public class CrmDealerServiceImpl implements CrmDealerService {

    @Resource
    private CrmDealerMapper dealerMapper;

    @Override
    public Long createDealer(CrmDealerSaveReqVO createReqVO) {
        CrmDealerDO dealer = BeanUtils.toBean(createReqVO, CrmDealerDO.class);
        dealerMapper.insert(dealer);
        return dealer.getId();
    }

    @Override
    public void updateDealer(CrmDealerSaveReqVO updateReqVO) {
        validateDealerExists(updateReqVO.getId());
        CrmDealerDO updateObj = BeanUtils.toBean(updateReqVO, CrmDealerDO.class);
        dealerMapper.updateById(updateObj);
    }

    @Override
    public void deleteDealer(Long id) {
        validateDealerExists(id);
        dealerMapper.deleteById(id);
    }

    private void validateDealerExists(Long id) {
        if (dealerMapper.selectById(id) == null) {
            throw exception(DEALER_NOT_EXISTS);
        }
    }

    @Override
    public CrmDealerDO getDealer(Long id) {
        return dealerMapper.selectById(id);
    }

    @Override
    public PageResult<CrmDealerDO> getDealerPage(CrmDealerPageReqVO pageReqVO) {
        return dealerMapper.selectPage(pageReqVO);
    }

    /**
     * 合法的状态值：0-申请中 1-已准入 2-已冻结 3-已淘汰
     */
    private static final List<Integer> VALID_STATUSES = Arrays.asList(0, 1, 2, 3);

    @Override
    public void updateDealerStatus(Long id, Integer status) {
        // 1. 校验经销商存在
        validateDealerExists(id);
        // 2. 校验状态合法
        if (!VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("经销商准入状态(" + status + ")不合法，合法值：0-申请中 1-已准入 2-已冻结 3-已淘汰");
        }
        // 3. 更新状态
        CrmDealerDO update = new CrmDealerDO();
        update.setId(id);
        update.setStatus(status);
        dealerMapper.updateById(update);
    }
}
