package cn.iocoder.yudao.module.report.dal.dataobject.lreport;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * LuckReport 报表模板 DO
 * content 字段直接存储报表 XML 内容，不使用文件系统路径
 */
@TableName(value = "lreport_template", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LreportTemplateDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 报表显示名称 */
    private String name;

    /** 报表唯一标识（格式：db:名称，租户内唯一） */
    private String path;

    /** 报表 XML 内容（直接存储，非文件路径） */
    private String content;

    /** 当前版本号，每次保存自动递增 */
    private Integer version;

    /** 可见性：private=私有（仅创建者+有权限者）/ public=租户内公开 */
    private String visibility;

    /** 描述 */
    private String description;

    /** 文件夹ID（预留分组用） */
    private Long folderId;

    /** 状态：0=正常 1=禁用 */
    private Integer status;
}
