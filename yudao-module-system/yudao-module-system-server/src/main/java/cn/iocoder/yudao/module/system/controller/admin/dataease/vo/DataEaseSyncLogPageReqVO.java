package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - DataEase 同步日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DataEaseSyncLogPageReqVO extends PageParam {

    @Schema(description = "同步类型", example = "full")
    private String syncType;
}
