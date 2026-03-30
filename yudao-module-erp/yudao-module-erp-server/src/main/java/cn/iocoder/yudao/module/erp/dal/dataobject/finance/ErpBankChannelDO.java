package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 银行渠道 DO
 *
 * 管理银企直连、银联、第三方支付等渠道配置
 */
@TableName("erp_bank_channel")
@KeySequence("erp_bank_channel_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpBankChannelDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 渠道名称
     */
    private String name;
    /**
     * 银行编码（如 CMB、ICBC、CCB、ABC、BOC）
     */
    private String bankCode;
    /**
     * 渠道类型：1-银企直连 2-银联 3-第三方
     */
    private Integer channelType;
    /**
     * API 基础地址
     */
    private String apiBaseUrl;
    /**
     * 商户号/企业客户号
     */
    private String merchantId;
    /**
     * 应用 ID
     */
    private String appId;
    /**
     * 加密方式（RSA / SM2 / AES）
     */
    private String encryptType;
    /**
     * 签名方式（RSA2 / SM2 / MD5）
     */
    private String signType;
    /**
     * 银行公钥
     */
    private String publicKey;
    /**
     * 企业私钥
     */
    private String privateKey;
    /**
     * 证书路径
     */
    private String certPath;
    /**
     * 扩展配置（JSON）
     */
    private String extraConfig;
    /**
     * 状态：0-启用 1-停用
     */
    private Integer status;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 备注
     */
    private String remark;

}
