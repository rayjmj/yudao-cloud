package cn.iocoder.yudao.module.bpm.job.attendance;

import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceMachineDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceMachineMapper;
import cn.iocoder.yudao.module.bpm.job.InfraJobStatusChecker;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 考勤机心跳检查定时任务
 *
 * <p>每 5 分钟执行一次，检查所有考勤机的心跳状态：</p>
 * <ul>
 *   <li>如果设备 10 分钟内没有心跳上报，标记为「离线」</li>
 *   <li>如果设备 30 分钟内没有心跳上报，标记为「故障」</li>
 *   <li>方便管理员在「考勤机管理」页面实时掌握设备状态</li>
 * </ul>
 *
 * <p>管理入口：基础设施 → 定时任务</p>
 */
@Component
@Slf4j
public class AttendanceMachineHeartbeatCheckJob {

    private static final String HANDLER_NAME = "attendanceMachineHeartbeatCheckJob";

    /** 离线阈值：10 分钟无心跳 */
    private static final int OFFLINE_MINUTES = 10;
    /** 故障阈值：30 分钟无心跳 */
    private static final int FAULT_MINUTES = 30;

    @Resource
    private BpmAttendanceMachineMapper machineMapper;
    @Resource
    private InfraJobStatusChecker jobStatusChecker;

    /**
     * 每 5 分钟执行一次心跳检查
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void execute() {
        // 检查管理后台的任务状态，暂停则跳过
        if (!jobStatusChecker.shouldExecute(HANDLER_NAME)) {
            return;
        }
        log.info("[AttendanceMachineHeartbeatCheckJob] 开始检查考勤机心跳");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime offlineThreshold = now.minusMinutes(OFFLINE_MINUTES);
        LocalDateTime faultThreshold = now.minusMinutes(FAULT_MINUTES);

        int offlineCount = 0;
        int faultCount = 0;

        // 查询所有非删除的在线设备
        List<BpmAttendanceMachineDO> machines = machineMapper.selectList(
                new LambdaQueryWrapper<BpmAttendanceMachineDO>()
                        .eq(BpmAttendanceMachineDO::getStatus, 0) // 当前状态=在线
        );

        for (BpmAttendanceMachineDO machine : machines) {
            if (machine.getLastHeartbeatTime() == null) {
                continue; // 从未上报过心跳的设备跳过
            }

            BpmAttendanceMachineDO update = new BpmAttendanceMachineDO();
            update.setId(machine.getId());

            if (machine.getLastHeartbeatTime().isBefore(faultThreshold)) {
                // 超过 30 分钟无心跳 → 故障
                update.setStatus(2);
                machineMapper.updateById(update);
                faultCount++;
            } else if (machine.getLastHeartbeatTime().isBefore(offlineThreshold)) {
                // 超过 10 分钟无心跳 → 离线
                update.setStatus(1);
                machineMapper.updateById(update);
                offlineCount++;
            }
        }

        log.info("[AttendanceMachineHeartbeatCheckJob] 检查完成，标记离线 {} 台，标记故障 {} 台",
                offlineCount, faultCount);
    }

}
