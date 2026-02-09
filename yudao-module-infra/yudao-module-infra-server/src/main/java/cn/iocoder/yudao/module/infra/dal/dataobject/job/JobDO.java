package cn.iocoder.yudao.module.infra.dal.dataobject.job;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 定时任务 DO
 */
@TableName("infra_job")
@KeySequence("infra_job_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDO extends BaseDO {

    @TableId
    private Long id;

    /** 任务名称 */
    private String name;

    /**
     * 任务状态
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.job.JobStatusEnum}
     */
    private Integer status;

    /** 处理器的名字 */
    private String handlerName;

    /** 处理器的参数 */
    private String handlerParam;

    /** CRON 表达式 */
    private String cronExpression;

    /** 重试次数 */
    private Integer retryCount;

    /** 重试间隔（毫秒） */
    private Integer retryInterval;

    /** 监控超时时间（秒） */
    private Integer monitorTimeout;

}
