package cn.iocoder.yudao.module.erp.dal.dataobject.stock;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ERP 产品批次 DO
 *
 * 每个批次对应一个产品的一批入库记录，包含生产日期、有效期等信息。
 * 用于 FIFO 出库、近效期预警、UDI 追溯等场景。
 */
@TableName("erp_product_batch")
@KeySequence("erp_product_batch_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpProductBatchDO extends BaseDO {

    /**
     * 批次编号
     */
    @TableId
    private Long id;
    /**
     * 批次号（唯一）
     *
     * 格式：PC + yyyyMMdd + 6位自增
     */
    private String batchNo;
    /**
     * 产品编号
     *
     * 关联 {@link ErpProductDO#getId()}
     */
    private Long productId;
    /**
     * 生产日期
     */
    private LocalDate manufactureDate;
    /**
     * 有效期至
     */
    private LocalDate expiryDate;
    /**
     * 入库总数量
     */
    private BigDecimal totalCount;
    /**
     * 剩余可用数量
     */
    private BigDecimal remainCount;
    /**
     * 批次状态
     *
     * 0-正常 1-已锁定（召回等场景）2-已耗尽
     */
    private Integer status;
    /**
     * 供应商编号
     *
     * 关联 ErpSupplierDO#getId()
     */
    private Long supplierId;
    /**
     * 备注
     */
    private String remark;

}
