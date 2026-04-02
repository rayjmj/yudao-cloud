package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("hr_performance_scheme")
@KeySequence("hr_performance_scheme_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrPerformanceSchemeDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 方案名称 */
    private String name;
    /** 适用岗位（JSON） */
    private String applyPostIds;
    /** 考核周期：1-月度 2-季度 3-半年度 4-年度 */
    private Integer periodType;
    /** 状态：0-草稿 1-启用 2-停用 */
    private Integer status;
    /** 备注 */
    private String remark;

}
