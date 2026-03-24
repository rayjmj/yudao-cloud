package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 云盘传输记录创建 Request VO")
@Data
public class CloudTransferRecordCreateReqVO {

    @NotNull(message = "传输类型不能为空")
    @Schema(description = "传输类型：1-下载 2-上传", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    @Schema(description = "云盘文件ID", example = "1024")
    private Long fileId;

    @NotBlank(message = "文件名不能为空")
    @Schema(description = "文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目计划.xlsx")
    private String fileName;

    @Schema(description = "文件大小（字节）", example = "1024")
    private Long fileSize;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：1-进行中 2-成功 3-失败", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status;

    @Schema(description = "错误信息", example = "下载失败")
    private String errorMsg;

}
