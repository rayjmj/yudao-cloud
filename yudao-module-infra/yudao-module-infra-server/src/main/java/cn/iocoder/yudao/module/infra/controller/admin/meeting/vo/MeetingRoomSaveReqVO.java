package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 会议室新增/修改 Request VO")
@Data
public class MeetingRoomSaveReqVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "会议室名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "会议室名称不能为空")
    private String name;
    @Schema(description = "位置")
    private String location;
    @Schema(description = "容量（人数）")
    private Integer capacity;
    @Schema(description = "设备")
    private String equipment;
    @Schema(description = "是否需要审批")
    private Boolean needApproval;
    @Schema(description = "状态 0=禁用 1=启用", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer status;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "备注")
    private String remark;
}
