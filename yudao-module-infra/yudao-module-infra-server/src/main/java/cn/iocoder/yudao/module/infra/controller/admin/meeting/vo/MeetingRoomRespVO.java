package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 会议室 Response VO")
@Data
public class MeetingRoomRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "会议室名称")
    private String name;
    @Schema(description = "位置")
    private String location;
    @Schema(description = "容量")
    private Integer capacity;
    @Schema(description = "设备")
    private String equipment;
    @Schema(description = "是否需要审批")
    private Boolean needApproval;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
