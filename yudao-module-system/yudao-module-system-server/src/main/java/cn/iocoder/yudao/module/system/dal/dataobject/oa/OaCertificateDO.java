package cn.iocoder.yudao.module.system.dal.dataobject.oa;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDate;

@TableName("oa_certificate")
@KeySequence("oa_certificate_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OaCertificateDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String name;
    private String certNo;
    private Integer certType;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String issueAuthority;
    private String fileUrl;
    private Long custodianId;
    private Integer status;
    private Integer remindDays;
}
