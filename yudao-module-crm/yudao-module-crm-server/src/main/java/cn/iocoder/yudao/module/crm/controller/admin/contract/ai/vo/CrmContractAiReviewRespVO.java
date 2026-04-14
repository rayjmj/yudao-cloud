package cn.iocoder.yudao.module.crm.controller.admin.contract.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 合同 AI 审查记录 Response VO")
@Data
public class CrmContractAiReviewRespVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "关联的 CRM 合同 ID", example = "1")
    private Long contractId;

    @Schema(description = "合同文件名", example = "采购合同_v2.pdf")
    private String fileName;

    @Schema(description = "合同文件 URL", example = "https://oss.xxx.com/contract.pdf")
    private String fileUrl;

    @Schema(description = "审查状态：0=审查中, 1=已完成, 2=失败", example = "1")
    private Integer status;

    @Schema(description = "审查结果内容（Markdown 格式）")
    private String reviewContent;

    @Schema(description = "综合评分（0-100）", example = "85")
    private Integer overallScore;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
