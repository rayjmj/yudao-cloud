package cn.iocoder.yudao.module.crm.api.receivable;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.api.receivable.dto.CrmReceivableRespDTO;
import cn.iocoder.yudao.module.crm.dal.dataobject.receivable.CrmReceivableDO;
import cn.iocoder.yudao.module.crm.dal.mysql.receivable.CrmReceivableMapper;
import cn.iocoder.yudao.module.crm.enums.common.CrmAuditStatusEnum;
import cn.iocoder.yudao.module.crm.service.receivable.CrmReceivableService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
@Slf4j
public class CrmReceivableApiImpl implements CrmReceivableApi {

    @Resource
    @Lazy
    private CrmReceivableService receivableService;
    @Resource
    private CrmReceivableMapper receivableMapper;

    @Override
    public CommonResult<CrmReceivableRespDTO> getReceivable(Long id) {
        CrmReceivableDO receivable = receivableService.getReceivable(id);
        return success(BeanUtils.toBean(receivable, CrmReceivableRespDTO.class));
    }

    @Override
    public CommonResult<List<CrmReceivableRespDTO>> getReceivableList(Collection<Long> ids) {
        List<CrmReceivableDO> receivables = receivableService.getReceivableList(ids);
        return success(BeanUtils.toBean(receivables, CrmReceivableRespDTO.class));
    }

    @Override
    public CommonResult<Boolean> updateReceivableErpStatus(Long id, Long erpReceiptId) {
        CrmReceivableDO receivable = receivableService.getReceivable(id);
        if (receivable == null) {
            log.warn("[updateReceivableErpStatus] 回款不存在, id={}", id);
            return success(false);
        }
        // ERP 收款审核通过，回写 CRM 回款审核状态为通过
        if (!CrmAuditStatusEnum.APPROVE.getStatus().equals(receivable.getAuditStatus())) {
            receivableMapper.updateById(CrmReceivableDO.builder()
                    .id(id)
                    .auditStatus(CrmAuditStatusEnum.APPROVE.getStatus())
                    .remark((receivable.getRemark() != null ? receivable.getRemark() + "; " : "")
                            + "ERP收款单[" + erpReceiptId + "]审核通过")
                    .build());
            log.info("[updateReceivableErpStatus] 回写CRM回款状态成功, receivableId={}, erpReceiptId={}", id, erpReceiptId);
        }
        return success(true);
    }

}
