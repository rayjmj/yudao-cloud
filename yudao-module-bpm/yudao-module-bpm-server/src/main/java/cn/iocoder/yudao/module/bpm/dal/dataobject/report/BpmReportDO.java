package cn.iocoder.yudao.module.bpm.dal.dataobject.report;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

/**
 * 汇报记录 DO
 */
@TableName(value = "bpm_report", autoResultMap = true)
@KeySequence("bpm_report_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmReportDO extends BaseDO {

    /** 主键 */
    @TableId
    private Long id;

    /** 模板 ID */
    private Long templateId;

    /** 提交人 */
    private Long userId;

    /** 汇报标题 */
    private String title;

    /**
     * 汇报内容（JSON，与模板 fields 的 key 对应）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> content;

    /** 汇报日期 */
    private LocalDate reportDate;

    /** 状态：0=草稿 1=已提交 */
    private Integer status;

    /** 已读人数（冗余） */
    private Integer readCount;

    /** 评论数（冗余） */
    private Integer commentCount;

}
