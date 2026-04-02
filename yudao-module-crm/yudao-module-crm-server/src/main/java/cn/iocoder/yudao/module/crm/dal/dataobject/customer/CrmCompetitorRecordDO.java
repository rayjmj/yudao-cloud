package cn.iocoder.yudao.module.crm.dal.dataobject.customer;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * CRM 竞品动态记录 DO
 *
 * @author yudao
 */
@TableName(value = "crm_competitor_record")
@KeySequence("crm_competitor_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmCompetitorRecordDO extends BaseDO {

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
     * 科室编号
     *
     * 关联 CrmCustomerDepartmentDO 的 id 字段
     */
    private Long departmentId;

    /**
     * 竞品品牌
     */
    private String competitorBrand;

    /**
     * 竞品产品名称
     */
    private String competitorProduct;

    /**
     * 事件类型
     *
     * 1-竞品入驻 2-竞品降价 3-竞品学术活动 4-竞品中标 5-其他
     */
    private Integer eventType;

    /**
     * 事件内容详情
     */
    private String content;

    /**
     * 记录日期
     */
    private LocalDate recordDate;

    /**
     * 记录人用户编号
     *
     * 关联 AdminUserDO 的 id 字段
     */
    private Long recorderId;

}
