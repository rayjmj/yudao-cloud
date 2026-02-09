package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 考勤机推送打卡数据 Request VO
 *
 * 由实体考勤机设备调用，批量推送打卡记录
 */
@Schema(description = "考勤机 - 推送打卡记录 Request VO")
@Data
public class BpmAttendanceMachinePushReqVO {

    @Schema(description = "设备序列号", requiredMode = Schema.RequiredMode.REQUIRED, example = "SN202601001")
    @NotEmpty(message = "设备序列号不能为空")
    private String serialNumber;

    @Schema(description = "设备密钥", requiredMode = Schema.RequiredMode.REQUIRED, example = "abc123secret")
    @NotEmpty(message = "设备密钥不能为空")
    private String deviceSecret;

    @Schema(description = "打卡记录列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "打卡记录不能为空")
    private List<PunchRecord> records;

    @Data
    @Schema(description = "单条打卡记录")
    public static class PunchRecord {

        @Schema(description = "员工工号或用户 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10086")
        @NotNull(message = "员工标识不能为空")
        private Long userId;

        @Schema(description = "打卡时间（ISO 格式）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-02-07T09:00:00")
        @NotEmpty(message = "打卡时间不能为空")
        private String checkTime;

        @Schema(description = "打卡类型：1=上班，2=下班", example = "1")
        private Integer type;

        @Schema(description = "识别方式：1=指纹，2=人脸，3=刷卡", example = "2")
        private Integer verifyMode;

        @Schema(description = "拍照 URL（人脸识别留存）", example = "https://xxx/photo.jpg")
        private String photoUrl;

    }

}
