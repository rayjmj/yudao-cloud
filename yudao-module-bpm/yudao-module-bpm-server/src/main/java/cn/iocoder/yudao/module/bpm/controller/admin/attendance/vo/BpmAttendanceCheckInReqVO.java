package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 打卡 Request VO")
@Data
public class BpmAttendanceCheckInReqVO {

    @Schema(description = "打卡类型：1=上班，2=下班，3=外出，4=外出返回", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "打卡类型不能为空")
    private Integer type;

    @Schema(description = "纬度", requiredMode = Schema.RequiredMode.REQUIRED, example = "31.2304")
    @NotNull(message = "纬度不能为空")
    private BigDecimal latitude;

    @Schema(description = "经度", requiredMode = Schema.RequiredMode.REQUIRED, example = "121.4737")
    @NotNull(message = "经度不能为空")
    private BigDecimal longitude;

    @Schema(description = "反地理编码地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "上海市浦东新区xx路xx号")
    @NotNull(message = "地址不能为空")
    private String address;

    @Schema(description = "当前 WiFi SSID", example = "Company-WiFi")
    private String wifiName;

    @Schema(description = "当前 WiFi MAC", example = "AA:BB:CC:DD:EE:FF")
    private String wifiMac;

    @Schema(description = "设备标识", example = "xxxx-xxxx")
    private String deviceId;

    @Schema(description = "拍照 URL", example = "https://...")
    private String photoUrl;

    @Schema(description = "备注（外出打卡必填）", example = "拜访客户")
    private String remark;

    @Schema(description = "是否检测到虚拟定位", example = "false")
    private Boolean mockLocation;

}
