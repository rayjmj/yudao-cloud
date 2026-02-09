package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * CRM 下载中心 DO
 *
 * @author qoder
 */
@TableName("crm_download_file")
@KeySequence("crm_download_file_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmDownloadFileDO extends BaseDO {

    /**
     * 文件ID
     */
    @TableId
    private Long id;
    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 文件类型
     */
    private String fileType;
    /**
     * 文件大小(字节)
     */
    private Long fileSize;
    /**
     * 文件URL
     */
    private String fileUrl;
    /**
     * 文件分类：1-订单文件 2-报表文件 3-模板文件 4-其他
     */
    private Integer fileCategory;
    /**
     * 关联业务ID
     */
    private Long relationId;
    /**
     * 关联业务类型
     */
    private String relationType;
    /**
     * 下载次数
     */
    private Integer downloadCount;
    /**
     * 状态：1-生成中 2-可下载 3-已过期
     */
    private Integer status;
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

}
