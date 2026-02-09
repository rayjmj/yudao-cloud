package cn.iocoder.yudao.module.crm.controller.admin.order.vo.download;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 下载中心 Response VO")
@Data
public class CrmDownloadFileRespVO {

    @Schema(description = "文件ID", example = "1")
    private Long id;

    @Schema(description = "文件名称", example = "订单报表.xlsx")
    private String fileName;

    @Schema(description = "文件类型", example = "xlsx")
    private String fileType;

    @Schema(description = "文件大小(字节)", example = "10240")
    private Long fileSize;

    @Schema(description = "文件URL", example = "https://xxx.com/xxx.xlsx")
    private String fileUrl;

    @Schema(description = "文件分类", example = "1")
    private Integer fileCategory;

    @Schema(description = "关联业务ID", example = "1024")
    private Long relationId;

    @Schema(description = "关联业务类型", example = "order")
    private String relationType;

    @Schema(description = "下载次数", example = "10")
    private Integer downloadCount;

    @Schema(description = "状态", example = "2")
    private Integer status;

    @Schema(description = "过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
