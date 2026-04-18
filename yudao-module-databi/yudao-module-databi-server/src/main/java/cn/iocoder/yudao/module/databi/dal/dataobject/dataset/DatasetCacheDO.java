package cn.iocoder.yudao.module.databi.dal.dataobject.dataset;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DataBI 数据集缓存 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_dataset_cache", autoResultMap = true)
@KeySequence("databi_dataset_cache_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatasetCacheDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 数据集编号
     *
     * 关联 {@link DatasetDO#getId()}
     */
    private Long datasetId;
    /**
     * 缓存键
     */
    private String cacheKey;
    /**
     * 结果数据
     */
    private String resultData;
    /**
     * 行数
     */
    private Integer rowCount;
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

}
