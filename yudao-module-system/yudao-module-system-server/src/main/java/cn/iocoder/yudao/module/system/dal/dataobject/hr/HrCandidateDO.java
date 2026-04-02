package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("hr_candidate")
@KeySequence("hr_candidate_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrCandidateDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long demandId;
    private String name;
    private String mobile;
    private String email;
    private String resumeUrl;
    private Integer status;
    private String remark;
}
