package cn.iocoder.yudao.module.bpm.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.api.task.BpmProcessInstanceApi;
import cn.iocoder.yudao.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaPaymentRequestDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.oa.BpmOaPaymentRequestMapper;
import cn.iocoder.yudao.module.bpm.dal.redis.no.BpmNoRedisDAO;
import cn.iocoder.yudao.module.bpm.enums.task.BpmTaskStatusEnum;
import cn.iocoder.yudao.module.erp.api.finance.ErpOaFinanceApi;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpIntegratedJournalCreateReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class BpmOaPaymentRequestServiceImpl implements BpmOaPaymentRequestService {

    public static final String PROCESS_KEY = "oa_payment_request";

    /** 草稿状态 */
    private static final int STATUS_DRAFT = BpmTaskStatusEnum.NOT_START.getStatus();
    /** 驳回状态 */
    private static final int STATUS_REJECT = BpmTaskStatusEnum.REJECT.getStatus();

    @Resource
    private BpmOaPaymentRequestMapper paymentRequestMapper;
    @Resource
    private BpmProcessInstanceApi processInstanceApi;
    @Resource
    private BpmNoRedisDAO noRedisDAO;
    @Resource
    private ErpOaFinanceApi erpOaFinanceApi;

    @Override
    public Long createPaymentRequest(BpmOaPaymentRequestDO request) {
        // 自动生成申请单号（Redis 原子递增，并发安全）
        request.setRequestNo(noRedisDAO.generate(BpmNoRedisDAO.PAYMENT_REQUEST_NO_PREFIX));
        request.setStatus(STATUS_DRAFT);
        // 金额校验
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(OA_PAYMENT_REQUEST_AMOUNT_INVALID);
        }
        paymentRequestMapper.insert(request);
        return request.getId();
    }

    @Override
    public void updatePaymentRequest(BpmOaPaymentRequestDO request) {
        BpmOaPaymentRequestDO existing = paymentRequestMapper.selectById(request.getId());
        if (existing == null) {
            throw exception(OA_PAYMENT_REQUEST_NOT_EXISTS);
        }
        // 只允许草稿/驳回状态修改
        if (existing.getStatus() != STATUS_DRAFT && existing.getStatus() != STATUS_REJECT) {
            throw exception(OA_PAYMENT_REQUEST_STATUS_NOT_ALLOW);
        }
        // 金额校验
        if (request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(OA_PAYMENT_REQUEST_AMOUNT_INVALID);
        }
        paymentRequestMapper.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitPaymentRequest(Long id, Long userId) {
        BpmOaPaymentRequestDO request = paymentRequestMapper.selectById(id);
        if (request == null) {
            throw exception(OA_PAYMENT_REQUEST_NOT_EXISTS);
        }
        // 幂等：已提交过则跳过
        if (request.getProcessInstanceId() != null
                && BpmTaskStatusEnum.RUNNING.getStatus().equals(request.getStatus())) {
            return;
        }
        // 发起 BPM 流程
        Map<String, Object> processInstanceVariables = new HashMap<>();
        processInstanceVariables.put("amount", request.getAmount());
        processInstanceVariables.put("paymentType", request.getPaymentType());
        String processInstanceId = processInstanceApi.createProcessInstance(userId,
                new BpmProcessInstanceCreateReqDTO()
                        .setProcessDefinitionKey(PROCESS_KEY)
                        .setVariables(processInstanceVariables)
                        .setBusinessKey(String.valueOf(request.getId()))
        ).getCheckedData();
        // 更新状态为审批中
        paymentRequestMapper.updateById(new BpmOaPaymentRequestDO()
                .setId(id)
                .setProcessInstanceId(processInstanceId)
                .setStatus(BpmTaskStatusEnum.RUNNING.getStatus()));
    }

    @Override
    public void updatePaymentRequestStatus(Long id, Integer status) {
        BpmOaPaymentRequestDO request = paymentRequestMapper.selectById(id);
        if (request == null) {
            throw exception(OA_PAYMENT_REQUEST_NOT_EXISTS);
        }
        paymentRequestMapper.updateById(new BpmOaPaymentRequestDO().setId(id).setStatus(status));

        // 审批通过时，生成 ERP 记账凭证
        if (BpmTaskStatusEnum.APPROVE.getStatus().equals(status)
                && request.getPaymentId() == null
                && request.getAmount() != null
                && request.getAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            postPaymentJournalIfPossible(request);
        }
    }

    /**
     * 付款申请审批通过后生成 ERP 记账凭证
     */
    private void postPaymentJournalIfPossible(BpmOaPaymentRequestDO request) {
        if (request.getAccountId() == null) {
            log.warn("[postPaymentJournalIfPossible][requestId({}) 未设置费用科目 accountId，跳过 ERP 凭证]", request.getId());
            return;
        }
        try {
            ErpIntegratedJournalCreateReqDTO dto = new ErpIntegratedJournalCreateReqDTO();
            dto.setSourceType("OA_PAYMENT");
            dto.setSourceId(request.getId());
            dto.setPostingDate(request.getExpectedDate() != null ? request.getExpectedDate() : java.time.LocalDate.now());
            dto.setDebitAccountId(request.getAccountId());
            dto.setAmount(request.getAmount());
            dto.setCostCenterId(request.getCostCenterId());
            dto.setRemark("付款申请-" + request.getRequestNo());
            Long journalId = erpOaFinanceApi.createIntegratedJournal(dto).getCheckedData();
            paymentRequestMapper.updateById(new BpmOaPaymentRequestDO().setId(request.getId()).setPaymentId(journalId));
            log.info("[postPaymentJournalIfPossible][requestId({}) 成功生成 ERP 凭证 journalId={}]", request.getId(), journalId);
        } catch (Exception e) {
            log.error("[postPaymentJournalIfPossible][requestId({}) 生成 ERP 凭证失败]", request.getId(), e);
        }
    }

    @Override
    public void deletePaymentRequest(Long id) {
        BpmOaPaymentRequestDO request = paymentRequestMapper.selectById(id);
        if (request == null) {
            throw exception(OA_PAYMENT_REQUEST_NOT_EXISTS);
        }
        // 只允许草稿状态删除
        if (request.getStatus() != STATUS_DRAFT) {
            throw exception(OA_PAYMENT_REQUEST_STATUS_NOT_ALLOW);
        }
        paymentRequestMapper.deleteById(id);
    }

    @Override
    public BpmOaPaymentRequestDO getPaymentRequest(Long id) {
        return paymentRequestMapper.selectById(id);
    }

    @Override
    public PageResult<BpmOaPaymentRequestDO> getPaymentRequestPage(Integer pageNo, Integer pageSize, Long userId, Integer status) {
        return paymentRequestMapper.selectPage(pageNo, pageSize, userId, status);
    }
}
