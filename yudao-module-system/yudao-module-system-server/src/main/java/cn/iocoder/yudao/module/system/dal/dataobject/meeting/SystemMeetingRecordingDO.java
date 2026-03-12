package cn.iocoder.yudao.module.system.dal.dataobject.meeting;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 会议录制记录 DO（独立于企业云盘，不写入 infra_file）
 *
 * 录制文件保存到 Web 端配置的云盘（OSS），使用独立路径 meeting-recordings/，不显示在企业云盘模块
 *
 * @author yudao
 */
@TableName("system_meeting_recording")
@KeySequence("system_meeting_recording_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemMeetingRecordingDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 会议ID */
    private Long meetingId;

    /** LiveKit Egress 任务ID */
    private String egressId;

    /** 录制文件 URL（OSS 独立路径，不在云盘文件夹树中） */
    private String fileUrl;

    /** 状态：STARTING/RUNNING/COMPLETED/FAILED */
    private String status;
}
