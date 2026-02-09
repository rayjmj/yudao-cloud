package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 考勤组创建/修改 Request VO")
@Data
public class BpmAttendanceGroupSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "考勤组名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "总部考勤")
    @NotBlank(message = "考勤组名称不能为空")
    private String name;

    @Schema(description = "打卡类型：1=固定班制，2=弹性班制，3=自由打卡", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "打卡类型不能为空")
    private Integer type;

    @Schema(description = "适用员工 ID 列表")
    private List<Long> memberUserIds;

    @Schema(description = "适用部门 ID 列表")
    private List<Long> memberDeptIds;

    @Schema(description = "考勤负责人 ID 列表")
    private List<Long> leaderUserIds;

    @Schema(description = "状态：0=开启，1=关闭", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "这是备注")
    private String remark;

}
