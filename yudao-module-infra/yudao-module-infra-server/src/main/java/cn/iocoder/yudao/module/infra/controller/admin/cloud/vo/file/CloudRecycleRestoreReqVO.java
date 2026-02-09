package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 云盘回收站恢复/删除 Request VO")
@Data
public class CloudRecycleRestoreReqVO {

    @NotNull(message = "资源类型不能为空")
    @Schema(description = "资源类型：1-文件 2-文件夹", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer resourceType;

    @NotEmpty(message = "资源ID列表不能为空")
    @Schema(description = "资源ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1, 2, 3]")
    private List<Long> resourceIds;

}
