package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 员工异动 DO
 */
@TableName("hr_employee_transfer")
@KeySequence("hr_employee_transfer_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrEmployeeTransferDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 员工ID */
    private Long employeeId;
    /** 异动类型：1-调岗 2-调薪 3-晋升 4-降级 5-转正 6-离职 */
    private Integer transferType;
    /** 生效日期 */
    private LocalDate effectiveDate;
    /** 原部门ID */
    private Long oldDeptId;
    /** 新部门ID */
    private Long newDeptId;
    /** 原岗位ID */
    private Long oldPostId;
    /** 新岗位ID */
    private Long newPostId;
    /** 原职级 */
    private Integer oldJobLevel;
    /** 新职级 */
    private Integer newJobLevel;
    /** 原薪资 */
    private BigDecimal oldSalary;
    /** 新薪资 */
    private BigDecimal newSalary;
    /** 异动原因 */
    private String reason;
    /** 附件 */
    private String attachmentUrls;
    /** 状态：0-草稿 1-审批中 2-已生效 3-已驳回 */
    private Integer status;
}
