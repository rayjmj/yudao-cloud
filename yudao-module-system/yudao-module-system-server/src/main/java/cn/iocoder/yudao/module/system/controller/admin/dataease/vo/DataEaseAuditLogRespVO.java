package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - DataEase 审计日志响应 VO")
@Data
public class DataEaseAuditLogRespVO {
    private Long id;
    private String eventType;
    private String detail;
    private LocalDateTime createTime;
}
