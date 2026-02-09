package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "考勤机 - 推送打卡记录 Response VO")
@Data
public class BpmAttendanceMachinePushRespVO {

    @Schema(description = "成功处理的记录数", example = "5")
    private Integer successCount;

    @Schema(description = "失败的记录数", example = "0")
    private Integer failCount;

    @Schema(description = "提示信息", example = "推送成功")
    private String message;

}
