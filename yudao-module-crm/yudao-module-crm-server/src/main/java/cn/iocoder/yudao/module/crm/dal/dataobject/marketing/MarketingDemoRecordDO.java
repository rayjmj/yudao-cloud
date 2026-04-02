package cn.iocoder.yudao.module.crm.dal.dataobject.marketing;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * CRM 样品铺货/借出记录 DO
 *
 * @author yudao
 */
@TableName(value = "marketing_demo_record")
@KeySequence("marketing_demo_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingDemoRecordDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 样品库存编号
     */
    private Long demoStockId;
    /**
     * 医院 → crm_customer.id
     */
    private Long customerId;
    /**
     * 医师 → crm_doctor.id
     */
    private Long doctorId;
    /**
     * 铺货/借出日期
     */
    private LocalDate lendDate;
    /**
     * 归还日期
     */
    private LocalDate returnDate;
    /**
     * 状态：0-在用 1-已归还 2-已转采购 3-遗失
     */
    private Integer status;
    /**
     * 补货申请 → BPM → ERP出库
     */
    private String processInstanceId;

}
