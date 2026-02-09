package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 考勤机分页 Request VO")
@Data
public class BpmAttendanceMachinePageReqVO extends PageParam {

    @Schema(description = "设备名称", example = "前台人脸机")
    private String name;

    @Schema(description = "设备序列号", example = "SN202601001")
    private String serialNumber;

    @Schema(description = "设备类型：1=指纹机，2=人脸识别机，3=刷卡机，4=混合型", example = "2")
    private Integer deviceType;

    @Schema(description = "所属考勤组 ID", example = "1")
    private Long groupId;

    @Schema(description = "状态：0=在线，1=离线，2=故障", example = "0")
    private Integer status;

}
