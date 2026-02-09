package cn.iocoder.yudao.module.crm.controller.admin.order.vo.download;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 下载中心分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmDownloadFilePageReqVO extends PageParam {

    @Schema(description = "文件名称", example = "订单导出")
    private String fileName;

    @Schema(description = "文件类型", example = "xlsx")
    private String fileType;

    @Schema(description = "文件分类", example = "1")
    private Integer fileCategory;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "创建人", example = "admin")
    private String creator;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
