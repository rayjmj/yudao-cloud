package cn.iocoder.yudao.module.crm.dal.dataobject.contract;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * CRM 合同 AI 审查记录 DO
 */
@TableName("crm_contract_ai_review")
@KeySequence("crm_contract_ai_review_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmContractAiReviewDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 关联的 CRM 合同 ID（独立审查时为空）
     */
    private Long contractId;

    /**
     * 上传的合同文档文件名
     */
    private String fileName;

    /**
     * 上传的合同文档 URL（存储在文件服务）
     */
    private String fileUrl;

    /**
     * 审查状态：0=审查中, 1=已完成, 2=失败
     */
    private Integer status;

    /**
     * AI 审查结果内容（Markdown 格式）
     */
    private String reviewContent;

    /**
     * 综合评分（0-100）
     */
    private Integer overallScore;

    /**
     * 发起审查的用户 ID
     */
    private Long userId;

    /**
     * 使用的 AI 模型平台
     */
    private String platform;

    /**
     * 使用的 AI 模型标识
     */
    private String model;

    /**
     * 错误信息（失败时记录）
     */
    private String errorMessage;

}
