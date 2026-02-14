package cn.iocoder.yudao.module.infra.dal.dataobject.hr;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * HR 公告 DO
 */
@TableName("hr_announcement")
@KeySequence("hr_announcement_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrAnnouncementDO extends BaseDO {

    @TableId
    private Long id;
    /** 公告标题 */
    private String title;
    /** 公告内容（富文本 HTML） */
    private String content;
    /** 状态（0=关闭 1=开启） */
    private Integer status;
    /** 备注 */
    private String remark;
}
