package cn.iocoder.yudao.module.crm.api.incentive;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.crm.api.incentive.dto.CrmCommissionSummaryDTO;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.IncentiveCommissionRecordDO;
import cn.iocoder.yudao.module.crm.dal.mysql.incentive.IncentiveCommissionRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
public class CrmIncentiveApiImpl implements CrmIncentiveApi {

    @Resource
    private IncentiveCommissionRecordMapper commissionRecordMapper;

    @Override
    public CommonResult<CrmCommissionSummaryDTO> getCommissionSummary(Long userId, String periodValue) {
        List<IncentiveCommissionRecordDO> records = commissionRecordMapper.selectApprovedByUserAndPeriod(userId, periodValue);

        CrmCommissionSummaryDTO dto = new CrmCommissionSummaryDTO();
        dto.setUserId(userId);
        BigDecimal total = BigDecimal.ZERO;
        for (IncentiveCommissionRecordDO record : records) {
            if (record.getCommissionAmount() != null) {
                total = total.add(record.getCommissionAmount());
            }
        }
        dto.setApprovedCommission(total);

        return success(dto);
    }

}
