package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * CRM 渠道入库 DO
 *
 * @author qoder
 */
@TableName("crm_channel_inbound")
@KeySequence("crm_channel_inbound_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmChannelInboundDO extends BaseDO {

    /**
     * 入库ID
     */
    @TableId
    private Long id;
    /**
     * 单据编号
     */
    private String inboundNo;
    /**
     * 外采渠道
     */
    private String externalChannel;
    /**
     * 入库渠道ID
     */
    private Long channelId;
    /**
     * 入库渠道名称
     */
    private String channelName;
    /**
     * 入库类型：1-采购入库 2-退货入库 3-调拨入库 4-盘盈入库 5-其他
     */
    private Integer inboundType;
    /**
     * 入库方向
     */
    private String inboundDirection;
    /**
     * 入库日期
     */
    private LocalDate inboundDate;
    /**
     * 产品ID
     */
    private Long productId;
    /**
     * 商品名称
     */
    private String productName;
    /**
     * 商品编码
     */
    private String productNo;
    /**
     * 规格型号
     */
    private String specModel;
    /**
     * 入库数量
     */
    private Integer totalQuantity;
    /**
     * 单位
     */
    private String productUnit;
    /**
     * 出库单号
     */
    private String outboundNo;
    /**
     * 状态：1-已保存 2-已审核 3-已入库
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
