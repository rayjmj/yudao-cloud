package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - DataEase 审计日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DataEaseAuditLogPageReqVO extends PageParam {

    @Schema(description = "事件类型", example = "oidc_callback_success")
    private String eventType;
}
