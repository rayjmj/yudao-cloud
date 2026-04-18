package cn.iocoder.yudao.module.databi.controller.admin.entry.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 录入记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class EntryRecordPageReqVO extends PageParam {

    @Schema(description = "任务编号", example = "1024")
    private Long taskId;

    @Schema(description = "表单编号", example = "2048")
    private Long formId;

}
