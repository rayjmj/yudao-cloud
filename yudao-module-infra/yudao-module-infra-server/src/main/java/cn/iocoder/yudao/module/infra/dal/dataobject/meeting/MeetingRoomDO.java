package cn.iocoder.yudao.module.infra.dal.dataobject.meeting;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 会议室 DO
 */
@TableName("meeting_room")
@KeySequence("meeting_room_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingRoomDO extends BaseDO {

    @TableId
    private Long id;
    /** 会议室名称 */
    private String name;
    /** 位置（如楼层/区域） */
    private String location;
    /** 容量（人数） */
    private Integer capacity;
    /** 设备（投影/白板/电话等） */
    private String equipment;
    /** 是否需要审批（false=否 true=是） */
    private Boolean needApproval;
    /** 状态（0=禁用 1=启用） */
    private Integer status;
    /** 排序 */
    private Integer sort;
    /** 备注 */
    private String remark;
}
