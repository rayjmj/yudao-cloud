package cn.iocoder.yudao.module.crm.dal.dataobject.compliance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * CRM 经销商资质 DO
 *
 * @author yudao
 */
@TableName("compliance_dealer_qualification")
@KeySequence("compliance_dealer_qualification_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceDealerQualificationDO extends BaseDO {

    /**
     * 主键编号
     */
    @TableId
    private Long id;

    /**
     * 经销商编号
     *
     * 关联 CrmCustomerDO 的 id 字段，为经销商类型
     */
    private Long dealerId;

    /**
     * 资质类型
     *
     * 1-营业执照 2-经营许可证 3-GSP证书
     */
    private Integer qualType;

    /**
     * 资质编号
     */
    private String qualNo;

    /**
     * 有效期开始日期
     */
    private LocalDate validFrom;

    /**
     * 有效期截止日期
     */
    private LocalDate validTo;

    /**
     * 资质文件地址
     */
    private String fileUrl;

    /**
     * 状态
     *
     * 0-有效 1-即将过期 2-已过期
     */
    private Integer status;

}
