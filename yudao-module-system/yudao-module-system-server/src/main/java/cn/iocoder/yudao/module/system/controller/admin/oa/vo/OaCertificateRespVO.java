package cn.iocoder.yudao.module.system.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "证照管理 Response VO")
@Data
public class OaCertificateRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "证照名称")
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
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
