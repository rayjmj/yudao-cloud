package cn.iocoder.yudao.module.erp.service.production;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking.ErpMaterialPickingPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.production.ErpMaterialPickingItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.production.ErpMaterialPickingMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.stock.ErpStockRecordBizTypeEnum;
import cn.iocoder.yudao.module.erp.service.stock.ErpStockRecordService;
import cn.iocoder.yudao.module.erp.service.stock.bo.ErpStockRecordCreateReqBO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
public class ErpMaterialPickingServiceImpl implements ErpMaterialPickingService {

    @Resource
    private ErpMaterialPickingMapper pickingMapper;
    @Resource
    private ErpMaterialPickingItemMapper pickingItemMapper;
    @Resource
    private ErpStockRecordService stockRecordService;
    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPicking(ErpMaterialPickingDO picking, List<ErpMaterialPickingItemDO> items) {
        String pickingNo = generatePickingNo();
        picking.setPickingNo(pickingNo);
        pickingMapper.insert(picking);

        // 插入领料明细
        if (items != null && !items.isEmpty()) {
            items.forEach(item -> item.setPickingId(picking.getId()));
            pickingItemMapper.insertBatch(items);
        }
        return picking.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePickingStatus(Long id, Integer status) {
        ErpMaterialPickingDO picking = pickingMapper.selectById(id);
        if (picking == null) {
            throw exception(MATERIAL_PICKING_NOT_EXISTS);
        }
        // 状态流转校验：草稿(0)→已审核(10)→已反审核(20)
        if (status == 10 && picking.getStatus() != 0) {
            throw exception(MATERIAL_PICKING_STATUS_INVALID);
        }
        if (status == 20 && picking.getStatus() != 10) {
            throw exception(MATERIAL_PICKING_STATUS_INVALID);
        }

        pickingMapper.updateById(ErpMaterialPickingDO.builder().id(id).status(status).build());

        // 审核通过：扣减库存
        if (status == 10) {
            List<ErpMaterialPickingItemDO> items = pickingItemMapper.selectListByPickingId(id);
            for (ErpMaterialPickingItemDO item : items) {
                stockRecordService.createStockRecord(new ErpStockRecordCreateReqBO(
                        item.getMaterialId(), picking.getWarehouseId(), item.getPickedQty().negate(),
                        ErpStockRecordBizTypeEnum.MATERIAL_PICKING.getType(), id, item.getId(), picking.getPickingNo()));
            }
        }
        // 反审核：回退库存
        if (status == 20) {
            List<ErpMaterialPickingItemDO> items = pickingItemMapper.selectListByPickingId(id);
            for (ErpMaterialPickingItemDO item : items) {
                stockRecordService.createStockRecord(new ErpStockRecordCreateReqBO(
                        item.getMaterialId(), picking.getWarehouseId(), item.getPickedQty(),
                        ErpStockRecordBizTypeEnum.MATERIAL_PICKING_CANCEL.getType(), id, item.getId(), picking.getPickingNo()));
            }
        }
    }

    @Override
    public ErpMaterialPickingDO getPicking(Long id) {
        return pickingMapper.selectById(id);
    }

    @Override
    public String generatePickingNo() {
        return noRedisDAO.generate("MP");
    }

    @Override
    public List<ErpMaterialPickingItemDO> getPickingItems(Long pickingId) {
        return pickingItemMapper.selectListByPickingId(pickingId);
    }

    @Override
    public PageResult<ErpMaterialPickingDO> getPickingPage(ErpMaterialPickingPageReqVO pageReqVO) {
        return pickingMapper.selectPage(pageReqVO);
    }

}
