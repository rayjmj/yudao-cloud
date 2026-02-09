package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Schema(description = "管理后台 - 今日打卡状态 Response VO")
@Data
public class BpmAttendanceTodayRespVO {

    @Schema(description = "考勤组信息")
    private GroupInfo group;

    @Schema(description = "班次信息")
    private ShiftInfo shift;

    @Schema(description = "打卡地点列表")
    private List<LocationInfo> locations;

    @Schema(description = "今日打卡记录")
    private List<RecordInfo> records;

    @Schema(description = "下一步动作：check_in / check_out / done", example = "check_in")
    private String nextAction;

    @Schema(description = "是否要求拍照")
    private Boolean requirePhoto;

    @Schema(description = "是否检测虚拟定位")
    private Boolean detectMockLocation;

    @Data
    public static class GroupInfo {
        private Long id;
        private String name;
        private Integer type;
    }

    @Data
    public static class ShiftInfo {
        private Long id;
        private String name;
        private String checkInTime;
        private String checkOutTime;
    }

    @Data
    public static class LocationInfo {
        private String name;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private Integer radius;
    }

    @Data
    public static class RecordInfo {
        private Integer type;
        private LocalDateTime checkTime;
        private Integer status;
        private Integer locationResult;
        private String address;
        private String remark;
    }

}
