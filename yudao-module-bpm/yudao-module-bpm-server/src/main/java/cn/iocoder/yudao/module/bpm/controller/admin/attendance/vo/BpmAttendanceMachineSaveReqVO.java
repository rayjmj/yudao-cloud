package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 考勤机新增/修改 Request VO")
@Data
public class BpmAttendanceMachineSaveReqVO {

    @Schema(description = "编号（修改时必传）", example = "1")
    private Long id;

    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "前台人脸机")
    @NotEmpty(message = "设备名称不能为空")
    private String name;

    @Schema(description = "设备序列号", requiredMode = Schema.RequiredMode.REQUIRED, example = "SN202601001")
    @NotEmpty(message = "设备序列号不能为空")
    private String serialNumber;

    @Schema(description = "设备类型：1=指纹机，2=人脸识别机，3=刷卡机，4=混合型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "设备类型不能为空")
    private Integer deviceType;

    @Schema(description = "设备品牌：zkteco/hikvision/dahua/dingtalk/generic", requiredMode = Schema.RequiredMode.REQUIRED, example = "zkteco")
    @NotEmpty(message = "设备品牌不能为空")
    private String brand;

    @Schema(description = "同步协议：adms/pull_sdk/isapi/webhook/api_push", example = "adms")
    private String syncProtocol;

    @Schema(description = "设备连接地址（SDK 拉取模式下使用）", example = "192.168.1.100")
    private String deviceAddress;

    @Schema(description = "设备连接端口", example = "4370")
    private Integer devicePort;

    @Schema(description = "通信密钥", example = "0")
    private String commPassword;

    @Schema(description = "所属考勤组 ID", example = "1")
    private Long groupId;

    @Schema(description = "安装位置", example = "A栋1楼大厅")
    private String location;

    @Schema(description = "设备 IP 地址", example = "192.168.1.100")
    private String ipAddress;

    @Schema(description = "纬度", example = "39.909230")
    private BigDecimal latitude;

    @Schema(description = "经度", example = "116.397428")
    private BigDecimal longitude;

    @Schema(description = "员工ID映射方式：user_id/work_no", example = "user_id")
    private String userMappingType;

    @Schema(description = "固件版本", example = "v2.1.0")
    private String firmwareVersion;

    @Schema(description = "备注", example = "前台入口处")
    private String remark;

}
