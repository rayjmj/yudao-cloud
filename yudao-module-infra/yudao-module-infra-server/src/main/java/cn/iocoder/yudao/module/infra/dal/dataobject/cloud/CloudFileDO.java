package cn.iocoder.yudao.module.infra.dal.dataobject.cloud;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 云盘文件 DO
 */
@TableName("infra_cloud_file")
@KeySequence("infra_cloud_file_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudFileDO extends BaseDO {

    /**
     * 编号
     */
    private Long id;

    /**
     * 文件名
     */
    private String name;

    /**
     * 原始文件名
     */
    private String originalName;

    /**
     * 所属文件夹ID
     */
    private Long folderId;

    /**
     * 文件路径（对应 infra_file 表的 path）
     */
    private String path;

    /**
     * 访问URL
     */
    private String url;

    /**
     * 文件大小（字节）
     */
    private Long size;

    /**
     * 文件类型（MIME）
     */
    private String type;

    /**
     * 文件扩展名
     */
    private String extension;

    /**
     * 空间类型
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum}
     */
    private Integer spaceType;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 上传者ID
     */
    private Long userId;

    /**
     * 关联的文件ID（infra_file表）
     */
    private Long fileId;

    /**
     * 是否删除（回收站）
     */
    private Boolean deleted;

    /**
     * 删除时间
     */
    private java.time.LocalDateTime deletedTime;

}
