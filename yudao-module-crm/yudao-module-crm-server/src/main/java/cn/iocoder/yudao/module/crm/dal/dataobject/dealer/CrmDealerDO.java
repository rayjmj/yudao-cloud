package cn.iocoder.yudao.module.crm.dal.dataobject.dealer;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDate;

@TableName("crm_dealer")
@KeySequence("crm_dealer_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmDealerDO extends BaseDO {

    @TableId
    private Long id;
    private String name;
    private String dealerNo;
    private Integer level;
    private Long parentId;
    private String regionIds;
    private String contactPerson;
    private String mobile;
    private String licenseNo;
    private LocalDate licenseExpireDate;
    private Integer status;
    private String remark;
}
