package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 打卡地点创建/修改 Request VO")
@Data
public class BpmAttendanceLocationSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "所属考勤组 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "所属考勤组不能为空")
    private Long groupId;

    @Schema(description = "地点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "总部办公室")
    @NotBlank(message = "地点名称不能为空")
    private String name;

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市朝阳区xxx大厦")
    @NotBlank(message = "详细地址不能为空")
    private String address;

    @Schema(description = "纬度", requiredMode = Schema.RequiredMode.REQUIRED, example = "39.9042")
    @NotNull(message = "纬度不能为空")
    private BigDecimal latitude;

    @Schema(description = "经度", requiredMode = Schema.RequiredMode.REQUIRED, example = "116.4074")
    @NotNull(message = "经度不能为空")
    private BigDecimal longitude;

    @Schema(description = "打卡范围（米）", requiredMode = Schema.RequiredMode.REQUIRED, example = "300")
    @NotNull(message = "打卡范围不能为空")
    private Integer radius;

}
