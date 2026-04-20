package cn.iocoder.yudao.module.report.dal.dataobject.lreport;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("lreport_folder")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LreportFolderDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String name;
    /** 父文件夹ID，0=根目录 */
    private Long parentId;
    private Integer sort;
}
