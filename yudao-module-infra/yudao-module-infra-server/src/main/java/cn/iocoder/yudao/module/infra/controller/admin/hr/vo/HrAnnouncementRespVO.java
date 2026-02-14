package cn.iocoder.yudao.module.infra.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - HR 公告 Response VO")
@Data
public class HrAnnouncementRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "公告标题")
    private String title;
    @Schema(description = "公告内容")
    private String content;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
