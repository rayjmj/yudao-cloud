package cn.iocoder.yudao.module.crm.dal.dataobject.dealer;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDate;

@TableName("crm_dealer_project_filing")
@KeySequence("crm_dealer_project_filing_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmDealerProjectFilingDO extends BaseDO {

    @TableId
    private Long id;
    private Long dealerId;
    private Long customerId;
    private Long productId;
    private String filingNo;
    private Integer status;
    private LocalDate protectEndDate;
    private String processInstanceId;
    private Integer auditStatus;
    private String remark;
}
