package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "员工异动 Response VO")
@Data
public class HrEmployeeTransferRespVO {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "员工ID")
    private Long employeeId;
    @Schema(description = "异动类型")
    private Integer transferType;
    @Schema(description = "生效日期")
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
    @Schema(description = "异动原因")
    private String reason;
    @Schema(description = "附件")
    private String attachmentUrls;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
