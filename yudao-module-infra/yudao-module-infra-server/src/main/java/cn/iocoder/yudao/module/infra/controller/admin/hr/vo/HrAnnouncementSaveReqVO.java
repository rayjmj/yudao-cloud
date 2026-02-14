package cn.iocoder.yudao.module.infra.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - HR 公告新增/修改 Request VO")
@Data
public class HrAnnouncementSaveReqVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "公告标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "公告标题不能为空")
    private String title;
    @Schema(description = "公告内容（富文本）")
    private String content;
    @Schema(description = "状态 0=关闭 1=开启", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
}
