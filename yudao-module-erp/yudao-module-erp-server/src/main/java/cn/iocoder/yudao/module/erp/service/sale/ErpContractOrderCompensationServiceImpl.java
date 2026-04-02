package cn.iocoder.yudao.module.erp.service.sale;

import cn.iocoder.yudao.module.crm.api.contract.CrmContractApi;
import cn.iocoder.yudao.module.crm.api.contract.dto.CrmContractRespDTO;
import cn.iocoder.yudao.module.erp.api.sale.dto.ErpSaleOrderCreateReqDTO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpContractOrderCompensationDO;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpContractOrderCompensationMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ErpContractOrderCompensationServiceImpl implements ErpContractOrderCompensationService {

    @Resource
    private ErpContractOrderCompensationMapper compensationMapper;
    @Resource
    private ErpSaleOrderService saleOrderService;
    @Resource
    private CrmContractApi contractApi;

    @Override
    public Long createCompensation(Long contractId, String contractNo, String errorMsg) {
        ErpContractOrderCompensationDO compensation = ErpContractOrderCompensationDO.builder()
                .contractId(contractId)
                .contractNo(contractNo)
                .retryCount(0)
                .maxRetry(3)
                .status(0)
                .errorMsg(errorMsg)
                .nextRetryTime(LocalDateTime.now().plusMinutes(5))
                .build();
        compensationMapper.insert(compensation);
        return compensation.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processPendingCompensations() {
        List<ErpContractOrderCompensationDO> list = compensationMapper.selectPendingList();
        for (ErpContractOrderCompensationDO compensation : list) {
            try {
                // 标记处理中
                compensationMapper.updateById(ErpContractOrderCompensationDO.builder()
                        .id(compensation.getId())
                        .status(1)
                        .build());

                // 重新获取合同信息并创建订单
                CrmContractRespDTO contract = contractApi.getContract(compensation.getContractId()).getCheckedData();
                ErpSaleOrderCreateReqDTO createReqDTO = buildSaleOrderFromContract(contract);
                Long orderId = saleOrderService.createSaleOrder(
                        cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean(createReqDTO,
                                cn.iocoder.yudao.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO.class));

                // 标记成功
                markSuccess(compensation.getId(), orderId);
                log.info("[processPendingCompensations][补偿成功] contractId={}, orderId={}", compensation.getContractId(), orderId);
            } catch (Exception e) {
                // 重试次数+1
                int newRetryCount = compensation.getRetryCount() + 1;
                if (newRetryCount >= compensation.getMaxRetry()) {
                    markFailed(compensation.getId(), e.getMessage());
                    log.error("[processPendingCompensations][补偿失败，达到最大重试次数] contractId={}", compensation.getContractId(), e);
                } else {
                    compensationMapper.updateById(ErpContractOrderCompensationDO.builder()
                            .id(compensation.getId())
                            .status(0)
                            .retryCount(newRetryCount)
                            .errorMsg(e.getMessage())
                            .nextRetryTime(LocalDateTime.now().plusMinutes(5 * newRetryCount))
                            .build());
                    log.warn("[processPendingCompensations][补偿失败，将重试] contractId={}, retryCount={}", compensation.getContractId(), newRetryCount, e);
                }
            }
        }
    }

    @Override
    public void markSuccess(Long id, Long orderId) {
        compensationMapper.updateById(ErpContractOrderCompensationDO.builder()
                .id(id)
                .status(2)
                .successOrderId(orderId)
                .build());
    }

    @Override
    public void markFailed(Long id, String errorMsg) {
        compensationMapper.updateById(ErpContractOrderCompensationDO.builder()
                .id(id)
                .status(3)
                .errorMsg(errorMsg)
                .build());
    }

    private ErpSaleOrderCreateReqDTO buildSaleOrderFromContract(CrmContractRespDTO contract) {
        // TODO: 实现合同到订单的转换逻辑
        return null;
    }

}
