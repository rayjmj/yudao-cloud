package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 打卡记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class BpmAttendanceRecordRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "员工 ID", example = "1")
    private Long userId;

    @Schema(description = "员工姓名", example = "张三")
    @ExcelProperty("员工")
    private String userName;

    @Schema(description = "部门名称", example = "研发部")
    @ExcelProperty("部门")
    private String deptName;

    @Schema(description = "考勤组 ID", example = "1")
    private Long groupId;

    @Schema(description = "班次 ID", example = "1")
    private Long shiftId;

    @Schema(description = "考勤日期")
    @ExcelProperty("考勤日期")
    private LocalDate attendanceDate;

    @Schema(description = "打卡类型：1=上班，2=下班，3=外出，4=外出返回", example = "1")
    @ExcelProperty(value = "打卡类型", converter = DictConvert.class)
    @DictFormat("attendance_check_type")
    private Integer type;

    @Schema(description = "打卡时间")
    @ExcelProperty("打卡时间")
    private LocalDateTime checkTime;

    @Schema(description = "打卡状态：0=正常，1=迟到，2=早退，3=缺卡，4=补卡，5=外勤", example = "0")
    @ExcelProperty(value = "打卡状态", converter = DictConvert.class)
    @DictFormat("attendance_check_status")
    private Integer status;

    @Schema(description = "定位结果：0=范围内，1=范围外，2=无法定位", example = "0")
    @ExcelProperty(value = "定位结果", converter = DictConvert.class)
    @DictFormat("attendance_location_result")
    private Integer locationResult;

    @Schema(description = "打卡地址", example = "上海市浦东新区xx路xx号")
    @ExcelProperty("打卡地址")
    private String address;

    @Schema(description = "打卡纬度")
    private BigDecimal latitude;

    @Schema(description = "打卡经度")
    private BigDecimal longitude;

    @Schema(description = "WiFi 名称")
    private String wifiName;

    @Schema(description = "拍照 URL")
    private String photoUrl;

    @Schema(description = "来源：0=手动打卡，1=考勤机，2=补卡，3=系统自动", example = "0")
    @ExcelProperty(value = "打卡来源", converter = DictConvert.class)
    @DictFormat("attendance_record_source")
    private Integer source;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
