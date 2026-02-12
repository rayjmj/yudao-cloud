package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 会议室分页 Request VO")
@Data
public class MeetingRoomPageReqVO extends PageParam {

    @Schema(description = "名称，模糊匹配")
    private String name;
    @Schema(description = "位置，模糊匹配")
    private String location;
    @Schema(description = "状态 0=禁用 1=启用")
    private Integer status;
}
