package cn.iocoder.yudao.module.bpm.dal.dataobject.attendance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 打卡地点 DO
 *
 * 允许打卡的地理围栏
 */
@TableName("bpm_attendance_location")
@KeySequence("bpm_attendance_location_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceLocationDO extends BaseDO {

    @TableId
    private Long id;

    /** 考勤组 ID */
    private Long groupId;

    /** 地点名称（如「公司总部」） */
    private String name;

    /** 详细地址 */
    private String address;

    /** 纬度 */
    private BigDecimal latitude;

    /** 经度 */
    private BigDecimal longitude;

    /** 允许打卡半径（米），默认 300 */
    private Integer radius;

    private Long tenantId;

}
