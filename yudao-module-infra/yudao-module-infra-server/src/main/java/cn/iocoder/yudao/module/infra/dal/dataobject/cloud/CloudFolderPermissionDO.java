package cn.iocoder.yudao.module.infra.dal.dataobject.cloud;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 云盘文件夹权限 DO
 */
@TableName("infra_cloud_folder_permission")
@KeySequence("infra_cloud_folder_permission_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudFolderPermissionDO extends BaseDO {

    /**
     * 编号
     */
    private Long id;

    /**
     * 文件夹ID
     */
    private Long folderId;

    /**
     * 授权对象类型：1-用户 2-角色 3-部门
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.CloudPermissionTargetTypeEnum}
     */
    private Integer targetType;

    /**
     * 授权对象ID
     */
    private Long targetId;

    /**
     * 权限级别：1-查看 2-上传 3-编辑 4-管理
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.CloudPermissionLevelEnum}
     */
    private Integer permission;

}
