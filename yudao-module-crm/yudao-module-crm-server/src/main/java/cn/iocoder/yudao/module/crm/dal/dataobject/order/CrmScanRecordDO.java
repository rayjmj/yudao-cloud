package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CRM 扫码记录 DO
 *
 * @author qoder
 */
@TableName("crm_scan_record")
@KeySequence("crm_scan_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmScanRecordDO extends BaseDO {

    /**
     * 记录ID
     */
    @TableId
    private Long id;
    /**
     * 单据编号
     */
    private String recordNo;
    /**
     * 单据状态：1-待确认 2-已确认
     */
    private Integer recordStatus;
    /**
     * 扫码时间
     */
    private LocalDateTime scanTime;
    /**
     * 出库渠道
     */
    private String outboundChannel;
    /**
     * 扫码日期
     */
    private LocalDate scanDate;
    /**
     * 已确内容
     */
    private String confirmedContent;
    /**
     * 品类
     */
    private String productCategory;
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
     * 业务类型
     */
    private String businessType;
    /**
     * 二维码内容
     */
    private String qrCode;
    /**
     * 扫码类型：1-入库 2-出库 3-盘点 4-查询
     */
    private Integer scanType;
    /**
     * 扫码数量
     */
    private Integer scanQuantity;
    /**
     * 扫码人ID
     */
    private Long scanUserId;
    /**
     * 扫码人名称
     */
    private String scanUserName;
    /**
     * 原单号
     */
    private String originalNo;
    /**
     * 扫码位置
     */
    private String location;
    /**
     * 备注
     */
    private String remark;

}
