package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * ERP 账簿 DO
 */
@TableName("erp_finance_book")
@KeySequence("erp_finance_book_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpFinanceBookDO extends BaseDO {

    @TableId
    private Long id;
    /** 账簿名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 状态：0-启用 1-停用 */
    private Integer status;

}
