package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 云盘传输记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CloudTransferRecordPageReqVO extends PageParam {

    @Schema(description = "传输类型：1-下载 2-上传", example = "1")
    private Integer type;

    @Schema(description = "状态：1-进行中 2-成功 3-失败", example = "2")
    private Integer status;

    @Schema(description = "文件名（模糊匹配）", example = "项目")
    private String fileName;

}
