package cn.iocoder.yudao.module.databi.dal.dataobject.favorite;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DataBI 收藏 DO
 *
 * @author DataBI
 */
@TableName("databi_favorite")
@KeySequence("databi_favorite_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteDO implements Serializable {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 资源类型
     */
    private Integer resourceType;
    /**
     * 资源编号
     */
    private Long resourceId;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 租户编号
     */
    private Long tenantId;

}
