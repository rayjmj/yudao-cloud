package cn.iocoder.yudao.module.system.job;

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
 */
@Component("systemInfraJobStatusChecker")
@Slf4j
public class InfraJobStatusChecker {

    private static final int STATUS_NORMAL = 1;

    @Resource
    private InfraJobStatusMapper infraJobStatusMapper;

    public boolean shouldExecute(String handlerName) {
        try {
            Integer status = infraJobStatusMapper.selectStatusByHandlerName(handlerName);
            if (status == null) {
                return true;
            }
            if (status != STATUS_NORMAL) {
                log.debug("[{}] 任务已暂停（status={}），跳过执行", handlerName, status);
                return false;
            }
            return true;
        } catch (Exception e) {
            log.warn("[{}] 查询任务状态失败，默认执行: {}", handlerName, e.getMessage());
            return true;
        }
    }

    @Mapper
    public interface InfraJobStatusMapper {
        @Select("SELECT status FROM infra_job WHERE handler_name = #{handlerName} AND deleted = 0 LIMIT 1")
        Integer selectStatusByHandlerName(@Param("handlerName") String handlerName);
    }
}
