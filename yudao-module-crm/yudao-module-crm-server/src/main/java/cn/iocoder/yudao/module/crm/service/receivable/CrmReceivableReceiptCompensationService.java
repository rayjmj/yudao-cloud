package cn.iocoder.yudao.module.crm.service.receivable;

import cn.iocoder.yudao.module.crm.dal.dataobject.receivable.CrmReceivableDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.receivable.CrmReceivableReceiptCompensationDO;
import cn.iocoder.yudao.module.crm.dal.mysql.receivable.CrmReceivableMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.receivable.CrmReceivableReceiptCompensationMapper;
import cn.iocoder.yudao.module.crm.framework.config.CrmFinanceReceiptProperties;
import cn.iocoder.yudao.module.erp.api.finance.ErpFinanceReceiptApi;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpFinanceReceiptCreateReqDTO;
import cn.iocoder.yudao.module.erp.api.sale.ErpSaleOrderApi;
import cn.hutool.core.collection.ListUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CRM 回款→ERP收款单 补偿 Service
 */
@Service
@Slf4j
public class CrmReceivableReceiptCompensationService {

    @Resource
    private CrmReceivableReceiptCompensationMapper compensationMapper;
    @Resource
    private CrmReceivableMapper receivableMapper;
    @Resource
    private ErpFinanceReceiptApi erpFinanceReceiptApi;
    @Resource
    private ErpSaleOrderApi erpSaleOrderApi;
    @Resource
    private CrmFinanceReceiptProperties crmFinanceReceiptProperties;

    /**
     * 创建补偿记录
     */
    public Long createCompensation(Long receivableId, String errorMsg) {
        CrmReceivableReceiptCompensationDO compensation = CrmReceivableReceiptCompensationDO.builder()
                .receivableId(receivableId)
                .retryCount(0)
                .maxRetry(3)
                .status(0)
                .errorMsg(errorMsg)
                .nextRetryTime(LocalDateTime.now().plusMinutes(5))
                .build();
        compensationMapper.insert(compensation);
        return compensation.getId();
    }

    /**
     * 处理待补偿记录（定时任务调用）
     */
    public void processPendingCompensations() {
        List<CrmReceivableReceiptCompensationDO> list = compensationMapper.selectPendingList();
        for (CrmReceivableReceiptCompensationDO compensation : list) {
            try {
                // 标记处理中
                compensationMapper.updateById(CrmReceivableReceiptCompensationDO.builder()
                        .id(compensation.getId())
                        .status(1)
                        .build());

                CrmReceivableDO receivable = receivableMapper.selectById(compensation.getReceivableId());
                if (receivable == null) {
                    compensationMapper.updateById(CrmReceivableReceiptCompensationDO.builder()
                            .id(compensation.getId())
                            .status(3)
                            .errorMsg("回款记录不存在")
                            .build());
                    continue;
                }

                // 构建收款单请求
                ErpFinanceReceiptCreateReqDTO createReqDTO = new ErpFinanceReceiptCreateReqDTO();
                createReqDTO.setCustomerId(receivable.getCustomerId());
                createReqDTO.setCrmReceivableId(receivable.getId());
                createReqDTO.setReceiptTime(receivable.getReturnTime());
                createReqDTO.setTotalPrice(receivable.getPrice());
                createReqDTO.setRemark("CRM回款[" + receivable.getNo() + "]补偿自动创建");

                // 尝试关联出库单
                if (receivable.getContractId() != null) {
                    Long saleOutId = erpSaleOrderApi.getFirstSaleOutIdByCrmContractId(receivable.getContractId()).getCheckedData();
                    if (saleOutId != null) {
                        ErpFinanceReceiptCreateReqDTO.Item line = new ErpFinanceReceiptCreateReqDTO.Item();
                        line.setBizType("sale_out");
                        line.setBizId(saleOutId);
                        line.setReceiptPrice(receivable.getPrice());
                        line.setRemark("CRM回款补偿核销出库");
                        createReqDTO.setItems(ListUtil.of(line));
                    }
                }

                Long receiptId = erpFinanceReceiptApi.createFinanceReceipt(createReqDTO).getCheckedData();

                if (Boolean.TRUE.equals(crmFinanceReceiptProperties.getAutoApprove()) && receiptId != null) {
                    erpFinanceReceiptApi.approveFinanceReceiptForCrm(receiptId);
                }

                // 标记成功
                compensationMapper.updateById(CrmReceivableReceiptCompensationDO.builder()
                        .id(compensation.getId())
                        .status(2)
                        .successReceiptId(receiptId)
                        .build());
                log.info("[processPendingCompensations][补偿成功] receivableId={}, receiptId={}",
                        compensation.getReceivableId(), receiptId);
            } catch (Exception e) {
                int newRetryCount = compensation.getRetryCount() + 1;
                if (newRetryCount >= compensation.getMaxRetry()) {
                    compensationMapper.updateById(CrmReceivableReceiptCompensationDO.builder()
                            .id(compensation.getId())
                            .status(3)
                            .errorMsg(e.getMessage())
                            .build());
                    log.error("[processPendingCompensations][补偿失败，达到最大重试次数] receivableId={}",
                            compensation.getReceivableId(), e);
                } else {
                    compensationMapper.updateById(CrmReceivableReceiptCompensationDO.builder()
                            .id(compensation.getId())
                            .status(0)
                            .retryCount(newRetryCount)
                            .errorMsg(e.getMessage())
                            .nextRetryTime(LocalDateTime.now().plusMinutes(5L * newRetryCount))
                            .build());
                    log.warn("[processPendingCompensations][补偿失败，将重试] receivableId={}, retryCount={}",
                            compensation.getReceivableId(), newRetryCount, e);
                }
            }
        }
    }

}
