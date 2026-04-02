package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "员工异动保存 Request VO")
@Data
public class HrEmployeeTransferSaveReqVO {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "员工ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "员工ID不能为空")
    private Long employeeId;
    @Schema(description = "异动类型：1-调岗 2-调薪 3-晋升 4-降级 5-转正 6-离职", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "异动类型不能为空")
    private Integer transferType;
    @Schema(description = "生效日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "生效日期不能为空")
    private LocalDate effectiveDate;
    @Schema(description = "原部门ID")
    private Long oldDeptId;
    @Schema(description = "新部门ID")
    private Long newDeptId;
    @Schema(description = "原岗位ID")
    private Long oldPostId;
    @Schema(description = "新岗位ID")
    private Long newPostId;
    @Schema(description = "原职级")
    private Integer oldJobLevel;
    @Schema(description = "新职级")
    private Integer newJobLevel;
    @Schema(description = "原薪资")
    private BigDecimal oldSalary;
    @Schema(description = "新薪资")
    private BigDecimal newSalary;
    @Schema(description = "异动原因", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "异动原因不能为空")
    private String reason;
    @Schema(description = "附件")
    private String attachmentUrls;
}
