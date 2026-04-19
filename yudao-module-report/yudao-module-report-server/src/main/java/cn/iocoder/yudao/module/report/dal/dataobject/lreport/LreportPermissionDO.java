package cn.iocoder.yudao.module.report.dal.dataobject.lreport;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * LuckReport 报表细粒度权限 DO
 * 支持 user/role/dept 三维度授权，权限级别：view/edit/manage
 */
@TableName(value = "lreport_permission", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LreportPermissionDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 报表模板ID */
    private Long templateId;

    /** 授权对象类型：user / role / dept */
    private String subjectType;

    /** 授权对象ID（用户ID / 角色ID / 部门ID） */
    private Long subjectId;

    /** 权限级别：view=查看 / edit=编辑 / manage=管理 */
    private String permission;
}
