package cn.iocoder.yudao.module.databi.dal.dataobject.folder;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * DataBI 文件夹 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_folder", autoResultMap = true)
@KeySequence("databi_folder_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FolderDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 文件夹名称
     */
    private String name;
    /**
     * 父文件夹编号
     */
    private Long parentId;
    /**
     * 资源类型
     */
    private Integer resourceType;
    /**
     * 排序
     */
    private Integer sort;

}
