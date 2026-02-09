package cn.iocoder.yudao.module.bpm.dal.dataobject.report;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 汇报接收人 DO
 */
@TableName("bpm_report_receiver")
@KeySequence("bpm_report_receiver_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmReportReceiverDO extends BaseDO {

    /** 主键 */
    @TableId
    private Long id;

    /** 汇报 ID */
    private Long reportId;

    /** 接收人 */
    private Long userId;

    /** 阅读状态：0=未读 1=已读 */
    private Integer readStatus;

    /** 阅读时间 */
    private LocalDateTime readTime;

}
