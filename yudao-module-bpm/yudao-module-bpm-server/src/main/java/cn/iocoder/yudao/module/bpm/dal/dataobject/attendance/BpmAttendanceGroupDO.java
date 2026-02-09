package cn.iocoder.yudao.module.bpm.dal.dataobject.attendance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 考勤组 DO
 *
 * 管理「谁用什么规则打卡」，类似企业微信的「考勤规则」
 */
@TableName(value = "bpm_attendance_group", autoResultMap = true)
@KeySequence("bpm_attendance_group_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceGroupDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 考勤组名称（如「总部考勤」「销售外勤」）
     */
    private String name;

    /**
     * 打卡类型：1=固定班制，2=弹性班制，3=自由打卡
     */
    private Integer type;

    /**
     * 适用员工 ID 列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> memberUserIds;

    /**
     * 适用部门 ID 列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> memberDeptIds;

    /**
     * 考勤负责人 ID 列表（可查看团队统计）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> leaderUserIds;

    /**
     * 状态：0=开启，1=关闭
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 租户 ID
     */
    private Long tenantId;

}
