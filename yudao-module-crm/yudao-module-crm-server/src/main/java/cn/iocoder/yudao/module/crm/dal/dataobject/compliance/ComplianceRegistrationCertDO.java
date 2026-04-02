package cn.iocoder.yudao.module.crm.dal.dataobject.compliance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * CRM 注册证管理 DO
 *
 * @author yudao
 */
@TableName("compliance_registration_cert")
@KeySequence("compliance_registration_cert_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceRegistrationCertDO extends BaseDO {

    /**
     * 主键编号
     */
    @TableId
    private Long id;

    /**
     * 产品编号
     *
     * 关联 CrmProductDO 的 id 字段
     */
    private Long productId;

    /**
     * 注册证编号
     */
    private String certNo;

    /**
     * 注册证名称
     */
    private String certName;

    /**
     * 医疗器械分类
     *
     * 1-一类 2-二类 3-三类
     */
    private Integer deviceClass;

    /**
     * 注册人/备案人
     */
    private String registrant;

    /**
     * 生产企业
     */
    private String manufacturer;

    /**
     * 有效期开始日期
     */
    private LocalDate validFrom;

    /**
     * 有效期截止日期
     */
    private LocalDate validTo;

    /**
     * 产品适用范围
     */
    private String scope;

    /**
     * 证书文件地址
     */
    private String fileUrl;

    /**
     * 状态
     *
     * 0-有效 1-即将过期 2-已过期
     */
    private Integer status;

}
