package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * CRM 渠道库存 DO
 *
 * @author qoder
 */
@TableName("crm_channel_stock")
@KeySequence("crm_channel_stock_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmChannelStockDO extends BaseDO {

    /**
     * 库存ID
     */
    @TableId
    private Long id;
    /**
     * 渠道ID
     */
    private Long channelId;
    /**
     * 渠道名称
     */
    private String channelName;
    /**
     * 产品ID
     */
    private Long productId;
    /**
     * 产品名称
     */
    private String productName;
    /**
     * 产品编号
     */
    private String productNo;
    /**
     * 规格类型
     */
    private String specType;
    /**
     * 批号
     */
    private String batchNo;
    /**
     * 基本单位
     */
    private String baseUnit;
    /**
     * 库存数量
     */
    private Integer stockQuantity;
    /**
     * 可用数量
     */
    private Integer availableQuantity;
    /**
     * 锁定数量
     */
    private Integer lockedQuantity;
    /**
     * 生产日期
     */
    private LocalDate productionDate;
    /**
     * 有效期限
     */
    private LocalDate expiryDate;
    /**
     * 仓库位置
     */
    private String warehouseLocation;

}
