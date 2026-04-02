package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Schema(description = "候选人 Response VO")
@Data
public class HrCandidateRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "招聘需求ID")
    private Long demandId;
    @Schema(description = "姓名")
    private String name;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "简历URL")
    private String resumeUrl;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
