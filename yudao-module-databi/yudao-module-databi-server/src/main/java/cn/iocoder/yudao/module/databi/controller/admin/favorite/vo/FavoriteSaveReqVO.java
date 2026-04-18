package cn.iocoder.yudao.module.databi.controller.admin.favorite.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 收藏 Request VO")
@Data
public class FavoriteSaveReqVO {

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "资源类型不能为空")
    private Integer resourceType;

    @Schema(description = "资源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "资源编号不能为空")
    private Long resourceId;

}
