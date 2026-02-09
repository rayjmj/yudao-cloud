package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 云盘文件夹批量删除 Request VO")
@Data
public class CloudFolderBatchDeleteReqVO {

    @NotEmpty(message = "文件夹编号列表不能为空")
    @Schema(description = "文件夹编号列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1, 2, 3]")
    private List<Long> ids;

}
