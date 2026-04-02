package cn.iocoder.yudao.module.erp.dal.dataobject.production;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("erp_work_order")
@KeySequence("erp_work_order_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpWorkOrderDO extends BaseDO {

    @TableId
    private Long id;
    private String workOrderNo;
    private Long productId;
    private Long bomId;
    private BigDecimal planQuantity;
    private BigDecimal completedQuantity;
    private Long warehouseId;
    private LocalDate planStartDate;
    private LocalDate planEndDate;
    private Integer status;
    private Integer sourceType;
    private Long sourceId;
    private String remark;

}
