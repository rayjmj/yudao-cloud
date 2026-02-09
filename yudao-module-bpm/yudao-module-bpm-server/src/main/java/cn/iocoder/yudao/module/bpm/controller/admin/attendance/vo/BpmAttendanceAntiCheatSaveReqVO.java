package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 防作弊配置创建/修改 Request VO")
@Data
public class BpmAttendanceAntiCheatSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "所属考勤组 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "所属考勤组不能为空")
    private Long groupId;

    @Schema(description = "是否要求拍照打卡", example = "false")
    private Boolean requirePhoto;

    @Schema(description = "是否检测虚拟定位", example = "true")
    private Boolean detectMockLocation;

    @Schema(description = "是否允许 PC 端打卡", example = "true")
    private Boolean allowPcCheck;

    @Schema(description = "是否限制打卡设备数", example = "false")
    private Boolean limitDevice;

    @Schema(description = "最大设备数", example = "3")
    private Integer maxDeviceCount;

}
