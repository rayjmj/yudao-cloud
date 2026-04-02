package cn.iocoder.yudao.module.crm.dal.dataobject.customer;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * CRM 客户科室 DO
 *
 * @author yudao
 */
@TableName(value = "crm_customer_department")
@KeySequence("crm_customer_department_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmCustomerDepartmentDO extends BaseDO {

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
     * 科室名称
     */
    private String name;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactMobile;

    /**
     * 已安装设备信息（JSON格式）
     */
    private String installedDevices;

    /**
     * 竞品信息（JSON格式）
     */
    private String competitorInfo;

    /**
     * 备注
     */
    private String remark;

}
