package cn.iocoder.yudao.module.infra.dal.dataobject.job;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 定时任务日志 DO
 */
@TableName("infra_job_log")
@KeySequence("infra_job_log_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobLogDO extends BaseDO {

    @TableId
    private Long id;

    /** 任务编号 */
    private Long jobId;

    /** 处理器的名字 */
    private String handlerName;

    /** 处理器的参数 */
    private String handlerParam;

    /** 第几次执行 */
    private Integer executeIndex;

    /** 开始执行时间 */
    private LocalDateTime beginTime;

    /** 结束执行时间 */
    private LocalDateTime endTime;

    /** 执行时长（毫秒） */
    private Integer duration;

    /**
     * 状态
     * 1 - 运行中
     * 2 - 成功
     * 3 - 失败
     */
    private Integer status;

    /** 结果数据 */
    private String result;

}
