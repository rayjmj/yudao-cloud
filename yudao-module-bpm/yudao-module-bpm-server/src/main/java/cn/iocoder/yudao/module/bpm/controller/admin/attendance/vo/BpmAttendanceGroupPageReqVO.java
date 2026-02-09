package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 考勤组分页 Request VO")
@Data
public class BpmAttendanceGroupPageReqVO extends PageParam {

    @Schema(description = "考勤组名称", example = "总部考勤")
    private String name;

    @Schema(description = "打卡类型：1=固定班制，2=弹性班制，3=自由打卡", example = "1")
    private Integer type;

    @Schema(description = "状态：0=开启，1=关闭", example = "0")
    private Integer status;

}
