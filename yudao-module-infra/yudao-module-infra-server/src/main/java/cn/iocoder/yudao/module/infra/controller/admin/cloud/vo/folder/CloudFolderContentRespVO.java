package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder;

import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudFileRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 云盘文件夹内容 Response VO")
@Data
public class CloudFolderContentRespVO {

    @Schema(description = "子文件夹列表")
    private List<CloudFolderRespVO> folders;

    @Schema(description = "文件列表")
    private List<CloudFileRespVO> files;

    @Schema(description = "总数量")
    private Integer total;

}
