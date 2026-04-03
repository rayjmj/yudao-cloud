package cn.iocoder.yudao.module.bpm.dal.dataobject.oa;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDateTime;

@TableName("bpm_oa_seal")
@KeySequence("bpm_oa_seal_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmOaSealDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long userId;
    private String requestNo;
    private Integer sealType;
    private String usePurpose;
    private String documentName;
    private Integer copies;
    private LocalDateTime useTime;
    private String bizType;
    private Long bizId;
    private String processInstanceId;
    private Integer status;
}
