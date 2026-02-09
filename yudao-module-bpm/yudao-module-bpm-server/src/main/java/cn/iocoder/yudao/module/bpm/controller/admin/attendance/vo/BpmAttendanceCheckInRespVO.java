package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 打卡结果 Response VO")
@Data
public class BpmAttendanceCheckInRespVO {

    @Schema(description = "记录 ID", example = "12345")
    private Long id;

    @Schema(description = "打卡类型：1=上班，2=下班，3=外出，4=外出返回", example = "1")
    private Integer type;

    @Schema(description = "打卡时间")
    private LocalDateTime checkTime;

    @Schema(description = "打卡状态：0=正常，1=迟到，2=早退", example = "0")
    private Integer status;

    @Schema(description = "定位结果：0=范围内，1=范围外", example = "0")
    private Integer locationResult;

    @Schema(description = "提示消息", example = "上班打卡成功")
    private String message;

}
