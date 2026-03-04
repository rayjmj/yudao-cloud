package cn.iocoder.yudao.module.system.dal.dataobject.dataease;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DataEase 同步批次日志
 */
@TableName(value = "system_dataease_sync_log")
@KeySequence("system_dataease_sync_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataEaseSyncLogDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 同步批次号
     */
    private String jobId;

    /**
     * 同步类型：full / increment / check
     */
    private String syncType;

    /**
     * 请求地址
     */
    private String requestUrl;

    /**
     * 请求体（JSON）
     */
    private String requestPayload;

    /**
     * 响应体（JSON/文本）
     */
    private String responseBody;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 实际请求次数（含首轮）
     */
    private Integer attemptCount;

    /**
     * HTTP 状态码
     */
    private Integer httpStatus;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}
