package cn.iocoder.yudao.module.bpm.dal.dataobject.report;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 汇报评论 DO
 */
@TableName("bpm_report_comment")
@KeySequence("bpm_report_comment_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmReportCommentDO extends BaseDO {

    /** 主键 */
    @TableId
    private Long id;

    /** 汇报 ID */
    private Long reportId;

    /** 评论人 */
    private Long userId;

    /** 评论内容 */
    private String content;

    /** 父评论 ID（0=顶级评论） */
    private Long parentId;

}
