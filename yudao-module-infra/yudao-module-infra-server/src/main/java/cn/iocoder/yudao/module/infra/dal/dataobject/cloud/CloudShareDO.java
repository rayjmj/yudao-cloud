package cn.iocoder.yudao.module.infra.dal.dataobject.cloud;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 云盘分享 DO
 */
@TableName("infra_cloud_share")
@KeySequence("infra_cloud_share_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudShareDO extends BaseDO {

    /**
     * 编号
     */
    private Long id;

    /**
     * 分享类型
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.CloudShareTypeEnum}
     */
    private Integer shareType;

    /**
     * 资源类型：1-文件 2-文件夹
     */
    private Integer resourceType;

    /**
     * 资源ID
     */
    private Long resourceId;

    /**
     * 资源名称
     */
    private String resourceName;

    /**
     * 分享码（外链）
     */
    private String shareCode;

    /**
     * 提取码
     */
    private String password;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 查看次数
     */
    private Integer viewCount;

    /**
     * 下载次数
     */
    private Integer downloadCount;

    /**
     * 最大下载次数，null表示不限制
     */
    private Integer maxDownloadCount;

    /**
     * 状态：1-正常 2-已过期 3-已取消
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.CloudShareStatusEnum}
     */
    private Integer status;

    /**
     * 空间类型：1-个人 2-部门 3-企业
     *
     * 枚举 {@link cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum}
     */
    private Integer spaceType;

    /**
     * 创建者ID
     */
    private Long creatorUserId;

}
