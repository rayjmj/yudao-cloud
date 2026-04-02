package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

@TableName("hr_employee")
@KeySequence("hr_employee_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrEmployeeDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 关联系统用户 */
    private Long userId;
    /** 工号 */
    private String employeeNo;
    /** 姓名 */
    private String name;
    /** 性别：1-男 2-女 */
    private Integer gender;
    /** 身份证号（加密存储） */
    private String idCard;
    /** 出生日期 */
    private LocalDate birthDate;
    /** 学历：1-高中 2-大专 3-本科 4-硕士 5-博士 */
    private Integer education;
    /** 入职日期 */
    private LocalDate entryDate;
    /** 转正日期 */
    private LocalDate regularizationDate;
    /** 劳动合同起始日 */
    private LocalDate contractStartDate;
    /** 劳动合同到期日 */
    private LocalDate contractEndDate;
    /** 职级 */
    private Integer jobLevel;
    /** 类型：1-正式 2-试用 3-实习 4-外包 */
    private Integer employeeType;
    /** 状态：0-在职 1-离职 */
    private Integer status;
    /** 离职日期 */
    private LocalDate leaveDate;
    /** 紧急联系人 */
    private String emergencyContact;
    /** 紧急联系人电话 */
    private String emergencyMobile;

}
