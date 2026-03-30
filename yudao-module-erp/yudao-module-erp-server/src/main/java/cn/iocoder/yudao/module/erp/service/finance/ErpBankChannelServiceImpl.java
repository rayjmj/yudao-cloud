package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankChannelPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankChannelSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankChannelDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBankChannelMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
public class ErpBankChannelServiceImpl implements ErpBankChannelService {

    @Resource
    private ErpBankChannelMapper bankChannelMapper;

    @Override
    public Long createBankChannel(ErpBankChannelSaveReqVO createReqVO) {
        ErpBankChannelDO channel = BeanUtils.toBean(createReqVO, ErpBankChannelDO.class);
        bankChannelMapper.insert(channel);
        return channel.getId();
    }

    @Override
    public void updateBankChannel(ErpBankChannelSaveReqVO updateReqVO) {
        validateBankChannelExists(updateReqVO.getId());
        ErpBankChannelDO updateObj = BeanUtils.toBean(updateReqVO, ErpBankChannelDO.class);
        bankChannelMapper.updateById(updateObj);
    }

    @Override
    public void deleteBankChannel(Long id) {
        validateBankChannelExists(id);
        bankChannelMapper.deleteById(id);
    }

    private void validateBankChannelExists(Long id) {
        if (bankChannelMapper.selectById(id) == null) {
            throw exception(BANK_CHANNEL_NOT_EXISTS);
        }
    }

    @Override
    public ErpBankChannelDO getBankChannel(Long id) {
        return bankChannelMapper.selectById(id);
    }

    @Override
    public ErpBankChannelDO validateBankChannel(Long id) {
        ErpBankChannelDO channel = bankChannelMapper.selectById(id);
        if (channel == null) {
            throw exception(BANK_CHANNEL_NOT_EXISTS);
        }
        if (CommonStatusEnum.isDisable(channel.getStatus())) {
            throw exception(BANK_CHANNEL_NOT_ENABLE, channel.getName());
        }
        return channel;
    }

    @Override
    public PageResult<ErpBankChannelDO> getBankChannelPage(ErpBankChannelPageReqVO pageReqVO) {
        return bankChannelMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ErpBankChannelDO> getBankChannelListByStatus(Integer status) {
        return bankChannelMapper.selectListByStatus(status);
    }

}
