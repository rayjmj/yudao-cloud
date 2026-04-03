package cn.iocoder.yudao.module.system.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Schema(description = "证照管理保存 Request VO")
@Data
public class OaCertificateSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "证照名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "证照名称不能为空")
    private String name;
    @Schema(description = "证照编号")
    private String certNo;
    @Schema(description = "证照类型", example = "1")
    private Integer certType;
    @Schema(description = "发证日期")
    private LocalDate issueDate;
    @Schema(description = "到期日期")
    private LocalDate expiryDate;
    @Schema(description = "发证机关")
    private String issueAuthority;
    @Schema(description = "文件URL")
    private String fileUrl;
    @Schema(description = "保管人ID")
    private Long custodianId;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "提前提醒天数")
    private Integer remindDays;
}
