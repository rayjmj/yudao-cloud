package cn.iocoder.yudao.module.bpm.job;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 定时任务状态检查器
 *
 * <p>用于 @Scheduled 定时任务在执行前检查 infra_job 表中的状态。
 * 当管理后台将任务「暂停」后，@Scheduled 方法会跳过执行。</p>
 *
 * <p>使用方式：</p>
 * <pre>
 *   if (!jobStatusChecker.shouldExecute("attendanceMachineHeartbeatCheckJob")) {
 *       return;
 *   }
 * </pre>
 */
@Component
@Slf4j
public class InfraJobStatusChecker {

    /** 任务状态 - 正常（与 infra 模块的 JobStatusEnum.NORMAL 一致） */
    private static final int STATUS_NORMAL = 1;

    @Resource
    private InfraJobStatusMapper infraJobStatusMapper;

    /**
     * 判断指定任务是否应该执行
     *
     * @param handlerName 任务处理器名称（与 infra_job.handler_name 对应）
     * @return true=正常执行，false=已暂停或不存在，应跳过
     */
    public boolean shouldExecute(String handlerName) {
        try {
            Integer status = infraJobStatusMapper.selectStatusByHandlerName(handlerName);
            if (status == null) {
                // 数据库中没有此任务记录，默认执行
                return true;
            }
            if (status != STATUS_NORMAL) {
                log.debug("[{}] 任务已暂停（status={}），跳过执行", handlerName, status);
                return false;
            }
            return true;
        } catch (Exception e) {
            // 查询失败时默认执行，避免因数据库问题导致任务完全停止
            log.warn("[{}] 查询任务状态失败，默认执行: {}", handlerName, e.getMessage());
            return true;
        }
    }

    /**
     * 查询 infra_job 表任务状态的 Mapper
     */
    @Mapper
    public interface InfraJobStatusMapper {

        @Select("SELECT status FROM infra_job WHERE handler_name = #{handlerName} AND deleted = 0 LIMIT 1")
        Integer selectStatusByHandlerName(@Param("handlerName") String handlerName);
    }
}
