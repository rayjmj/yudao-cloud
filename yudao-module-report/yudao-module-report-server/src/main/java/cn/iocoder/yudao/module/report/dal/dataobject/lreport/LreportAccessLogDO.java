package cn.iocoder.yudao.module.report.dal.dataobject.lreport;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("lreport_access_log")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LreportAccessLogDO {

    @TableId
    private Long id;
    private Long templateId;
    private Long userId;
    private Long shareId;
    /** preview / export_pdf / export_excel */
    private String accessType;
    private Integer durationMs;
    private LocalDateTime accessTime;
    private Long tenantId;
}
