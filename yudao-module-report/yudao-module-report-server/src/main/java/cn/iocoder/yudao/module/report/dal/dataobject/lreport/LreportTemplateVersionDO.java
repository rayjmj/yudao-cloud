package cn.iocoder.yudao.module.report.dal.dataobject.lreport;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * LuckReport 报表版本历史 DO
 * 每次 saveReport 时将当前版本快照到此表
 */
@TableName(value = "lreport_template_version", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LreportTemplateVersionDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 所属报表模板ID */
    private Long templateId;

    /** 版本号 */
    private Integer version;

    /** 该版本完整 XML 快照 */
    private String content;

    /** 变更说明（预留） */
    private String changeLog;
}
