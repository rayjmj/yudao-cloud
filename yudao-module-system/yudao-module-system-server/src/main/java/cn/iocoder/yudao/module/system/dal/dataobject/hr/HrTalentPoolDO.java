package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 人才库分组 DO
 */
@TableName("hr_talent_pool")
@KeySequence("hr_talent_pool_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrTalentPoolDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 分组名称 */
    private String name;
    /** 父级ID */
    private Long parentId;
    /** 排序 */
    private Integer sort;
    /** 描述 */
    private String remark;

}
