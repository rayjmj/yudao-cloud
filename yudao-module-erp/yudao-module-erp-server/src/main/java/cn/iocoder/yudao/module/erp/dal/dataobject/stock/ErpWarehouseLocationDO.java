package cn.iocoder.yudao.module.erp.dal.dataobject.stock;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * ERP 仓库库位 DO
 *
 * 仓库下按 库区(areaCode) → 货架(shelfCode) → 层(level) 三级管理。
 * 支持温控标记（常温/阴凉/冷藏），满足医疗器械 GSP 存储要求。
 */
@TableName("erp_warehouse_location")
@KeySequence("erp_warehouse_location_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpWarehouseLocationDO extends BaseDO {

    /**
     * 库位编号
     */
    @TableId
    private Long id;
    /**
     * 仓库编号
     *
     * 关联 {@link ErpWarehouseDO#getId()}
     */
    private Long warehouseId;
    /**
     * 库位编码（唯一）
     *
     * 格式建议：仓库编码-库区-货架-层，如 WH01-A-01-3
     */
    private String locationCode;
    /**
     * 库位名称
     */
    private String locationName;
    /**
     * 库区编码
     *
     * 如 A、B、C 区
     */
    private String areaCode;
    /**
     * 货架编码
     *
     * 如 01、02
     */
    private String shelfCode;
    /**
     * 层数
     */
    private Integer level;
    /**
     * 温控类型
     *
     * 1-常温 2-阴凉 3-冷藏 4-冷冻
     */
    private Integer temperature;
    /**
     * 最大容量（可选，单位由业务定义）
     */
    private BigDecimal capacity;
    /**
     * 已占用容量
     */
    private BigDecimal usedCapacity;
    /**
     * 开启状态
     *
     * 枚举 {@link cn.iocoder.yudao.framework.common.enums.CommonStatusEnum}
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
