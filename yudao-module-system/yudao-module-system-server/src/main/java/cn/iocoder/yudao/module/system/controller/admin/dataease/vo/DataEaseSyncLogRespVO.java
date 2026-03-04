package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - DataEase 同步日志响应 VO")
@Data
public class DataEaseSyncLogRespVO {
    private Long id;
    private String jobId;
    private String syncType;
    private Boolean success;
    private Integer attemptCount;
    private Integer httpStatus;
    private String errorMsg;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String requestUrl;
}
