package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDateTime;

@TableName("hr_training_course")
@KeySequence("hr_training_course_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrTrainingCourseDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long planId;
    private String courseName;
    private String lecturer;
    private LocalDateTime courseTime;
    private String location;
    private Integer duration;
    private String content;
}
