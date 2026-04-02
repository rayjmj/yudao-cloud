package cn.iocoder.yudao.module.erp.service.sale;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpDeliveryConfirmationDO;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpDeliveryConfirmationMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
public class ErpDeliveryConfirmationServiceImpl implements ErpDeliveryConfirmationService {

    @Resource
    private ErpDeliveryConfirmationMapper confirmationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConfirmation(Long saleOutId, Long customerId, Integer creditTermDays) {
        // 检查是否已存在
        ErpDeliveryConfirmationDO existing = confirmationMapper.selectBySaleOutId(saleOutId);
        if (existing != null) {
            throw exception(DELIVERY_CONFIRMATION_ALREADY_CONFIRMED);
        }
        ErpDeliveryConfirmationDO confirmation = ErpDeliveryConfirmationDO.builder()
                .confirmationNo("QS" + System.currentTimeMillis())
                .saleOutId(saleOutId)
                .customerId(customerId)
                .confirmationToken(UUID.randomUUID().toString().replace("-", ""))
                .creditTermDays(creditTermDays != null ? creditTermDays : 30)
                .status(0) // 待签收
                .build();
        confirmationMapper.insert(confirmation);
        return confirmation.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmByToken(String token, String signerName, String signerPhone, String photoUrls) {
        ErpDeliveryConfirmationDO confirmation = confirmationMapper.selectByToken(token);
        if (confirmation == null) {
            throw exception(DELIVERY_CONFIRMATION_TOKEN_INVALID);
        }
        if (confirmation.getStatus() != 0) {
            throw exception(DELIVERY_CONFIRMATION_ALREADY_CONFIRMED);
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDate dueDate = now.toLocalDate().plusDays(confirmation.getCreditTermDays());
        confirmationMapper.updateById(ErpDeliveryConfirmationDO.builder()
                .id(confirmation.getId())
                .confirmTime(now)
                .confirmMethod(1) // H5签收
                .signerName(signerName)
                .signerPhone(signerPhone)
                .photoUrls(photoUrls)
                .dueDate(dueDate)
                .status(1) // 已签收
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmBySales(Long id, String signerName) {
        ErpDeliveryConfirmationDO confirmation = confirmationMapper.selectById(id);
        if (confirmation == null) {
            throw exception(DELIVERY_CONFIRMATION_NOT_EXISTS);
        }
        if (confirmation.getStatus() != 0) {
            throw exception(DELIVERY_CONFIRMATION_ALREADY_CONFIRMED);
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDate dueDate = now.toLocalDate().plusDays(confirmation.getCreditTermDays());
        confirmationMapper.updateById(ErpDeliveryConfirmationDO.builder()
                .id(id)
                .confirmTime(now)
                .confirmMethod(2) // 销售代确认
                .signerName(signerName)
                .dueDate(dueDate)
                .status(1) // 已签收
                .build());
    }

    @Override
    public ErpDeliveryConfirmationDO getConfirmation(Long id) {
        return confirmationMapper.selectById(id);
    }

    @Override
    public ErpDeliveryConfirmationDO getConfirmationByToken(String token) {
        return confirmationMapper.selectByToken(token);
    }

    @Override
    public PageResult<ErpDeliveryConfirmationDO> getConfirmationPage(PageParam pageParam, Long customerId, Integer status) {
        return confirmationMapper.selectPage(pageParam, customerId, status);
    }
}
