package cn.iocoder.yudao.module.infra.dal.dataobject.cloud;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 云盘文件夹 DO
 */
@TableName("infra_cloud_folder")
@KeySequence("infra_cloud_folder_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudFolderDO extends BaseDO {

    /**
     * 编号
     */
    private Long id;

    /**
     * 文件夹名称
     */
    private String name;

    /**
     * 父文件夹ID，null表示根目录
     */
    private Long parentId;

    /**
     * 完整路径，如：/部门文档/技术部/2024
     */
    private String path;

    /**
     * 空间类型
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum}
     */
    private Integer spaceType;

    /**
     * 所属部门ID（部门空间时使用）
     */
    private Long deptId;

    /**
     * 所有者ID（个人空间时使用）
     */
    private Long userId;

    /**
     * 默认权限级别
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.CloudPermissionLevelEnum}
     */
    private Integer permission;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 是否删除（回收站）
     */
    private Boolean deleted;

    /**
     * 删除时间
     */
    private java.time.LocalDateTime deletedTime;

}
