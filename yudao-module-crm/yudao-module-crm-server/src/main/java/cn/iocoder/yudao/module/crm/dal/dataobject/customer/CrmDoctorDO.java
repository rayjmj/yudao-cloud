package cn.iocoder.yudao.module.crm.dal.dataobject.customer;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * CRM 医师/KOL DO
 *
 * @author yudao
 */
@TableName(value = "crm_doctor")
@KeySequence("crm_doctor_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmDoctorDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 客户编号
     *
     * 关联 CrmCustomerDO 的 id 字段
     */
    private Long customerId;

    /**
     * 所属科室编号
     *
     * 关联 CrmCustomerDepartmentDO 的 id 字段
     */
    private Long departmentId;

    /**
     * 医师姓名
     */
    private String name;

    /**
     * 职称（如：主任医师、副主任医师等）
     */
    private String title;

    /**
     * 专业方向
     */
    private String specialty;

    /**
     * KOL级别
     *
     * 1-国家级 2-省级 3-区域级 4-普通
     */
    private Integer kolLevel;

    /**
     * 学术信息（发表论文、参会等）
     */
    private String academicInfo;

    /**
     * 是否完成培训认证
     */
    private Boolean trainingCertified;

    /**
     * 备注
     */
    private String remark;

}
