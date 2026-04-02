package cn.iocoder.yudao.module.crm.service.contract.listener;

import cn.iocoder.yudao.module.crm.dal.dataobject.contract.CrmContractDO;
import cn.iocoder.yudao.module.crm.dal.mysql.contract.CrmContractMapper;
import cn.iocoder.yudao.module.system.api.sign.event.ElectronicSignStatusEvent;
import cn.iocoder.yudao.module.system.api.sign.event.ElectronicSignStatusEventListener;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * CRM 合同电子签署状态监听器
 *
 * 当合同的电子签署完成/拒签/撤回时，回写合同的签署状态
 */
@Component
@Slf4j
public class CrmContractSignStatusListener extends ElectronicSignStatusEventListener {

    @Resource
    private CrmContractMapper contractMapper;

    @Override
    protected String getBizType() {
        return "contract";
    }

    @Override
    protected void onEvent(ElectronicSignStatusEvent event) {
        Long contractId = event.getBizId();
        CrmContractDO contract = contractMapper.selectById(contractId);
        if (contract == null) {
            log.warn("[onEvent] 合同不存在，contractId={}", contractId);
            return;
        }

        // 回写签署状态和签署文件URL
        CrmContractDO updateObj = new CrmContractDO();
        updateObj.setId(contractId);
        updateObj.setSignStatus(event.getStatus());
        if (event.getSignedUrl() != null) {
            updateObj.setSignedFileUrl(event.getSignedUrl());
        }
        contractMapper.updateById(updateObj);

        log.info("[onEvent] 合同签署状态回写成功，contractId={}, signStatus={}", contractId, event.getStatus());
    }

}
