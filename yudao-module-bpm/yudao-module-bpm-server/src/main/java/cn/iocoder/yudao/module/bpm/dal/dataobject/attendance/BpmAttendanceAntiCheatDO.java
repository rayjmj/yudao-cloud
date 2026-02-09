package cn.iocoder.yudao.module.bpm.dal.dataobject.attendance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 防作弊配置 DO
 */
@TableName("bpm_attendance_anti_cheat")
@KeySequence("bpm_attendance_anti_cheat_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceAntiCheatDO extends BaseDO {

    @TableId
    private Long id;

    /** 考勤组 ID */
    private Long groupId;

    /** 是否要求拍照打卡 */
    private Boolean requirePhoto;

    /** 是否检测虚拟定位 */
    private Boolean detectMockLocation;

    /** 是否允许 PC 端打卡 */
    private Boolean allowPcCheck;

    /** 是否限制打卡设备数 */
    private Boolean limitDevice;

    /** 最大设备数 */
    private Integer maxDeviceCount;

    private Long tenantId;

}
