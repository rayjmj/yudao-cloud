package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 简历标签关联 DO（多对多中间表）
 */
@TableName("hr_resume_tag")
@KeySequence("hr_resume_tag_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrResumeTagDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 简历ID */
    private Long resumeId;
    /** 标签ID */
    private Long tagId;

}
