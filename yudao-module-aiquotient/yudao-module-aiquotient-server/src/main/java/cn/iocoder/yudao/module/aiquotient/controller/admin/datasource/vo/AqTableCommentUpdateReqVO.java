package cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数表/字段自定义备注更新 Request VO")
@Data
public class AqTableCommentUpdateReqVO {

    @Schema(description = "表编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "表编号不能为空")
    private Long id;

    @Schema(description = "类型：table=表, field=字段", requiredMode = Schema.RequiredMode.REQUIRED, example = "table")
    @NotNull(message = "类型不能为空")
    private String type;

    @Schema(description = "自定义备注", example = "订单主表")
    private String customComment;

}
