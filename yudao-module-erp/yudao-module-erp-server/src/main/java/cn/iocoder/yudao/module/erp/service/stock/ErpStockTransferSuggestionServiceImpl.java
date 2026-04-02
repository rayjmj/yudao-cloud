package cn.iocoder.yudao.module.erp.service.stock;

import cn.iocoder.yudao.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.move.ErpStockMoveSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockTransferSuggestionDO;
import cn.iocoder.yudao.module.erp.dal.mysql.stock.ErpStockMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.stock.ErpStockTransferSuggestionMapper;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@Validated
public class ErpStockTransferSuggestionServiceImpl implements ErpStockTransferSuggestionService {

    @Resource
    private ErpStockTransferSuggestionMapper transferSuggestionMapper;
    @Resource
    private ErpStockMapper stockMapper;
    @Resource
    private ErpProductService productService;
    @Resource
    @Lazy
    private ErpStockMoveService stockMoveService;

    @Override
    public void generateTransferSuggestions() {
        // 获取所有启用状态产品
        List<ErpProductRespVO> products = productService.getProductVOListByStatus(
                cn.iocoder.yudao.framework.common.enums.CommonStatusEnum.ENABLE.getStatus());

        // 一次性查出所有库存，按 productId 分组（消除 N+1 查询）
        List<ErpStockDO> allStocks = stockMapper.selectList();
        Map<Long, List<ErpStockDO>> stocksByProduct = allStocks.stream()
                .collect(Collectors.groupingBy(ErpStockDO::getProductId));

        for (ErpProductRespVO product : products) {
            List<ErpStockDO> stocks = stocksByProduct.getOrDefault(product.getId(), Collections.emptyList());
            if (stocks.size() < 2) {
                continue;
            }

            // 计算各仓库库存均值
            BigDecimal totalCount = stocks.stream()
                    .map(ErpStockDO::getCount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avgCount = totalCount.divide(BigDecimal.valueOf(stocks.size()), 6, RoundingMode.HALF_UP);

            // 找出库存远高于均值（>2倍）和远低于均值（<0.5倍）的仓库
            List<ErpStockDO> overStocked = stocks.stream()
                    .filter(s -> s.getCount().compareTo(avgCount.multiply(BigDecimal.valueOf(2))) > 0)
                    .toList();
            List<ErpStockDO> underStocked = stocks.stream()
                    .filter(s -> s.getCount().compareTo(avgCount.multiply(BigDecimal.valueOf(0.5))) < 0
                            && s.getCount().compareTo(BigDecimal.ZERO) >= 0)
                    .toList();

            // 匹配多余的和不足的仓库，生成调拨建议
            for (ErpStockDO under : underStocked) {
                for (ErpStockDO over : overStocked) {
                    BigDecimal surplus = over.getCount().subtract(avgCount);
                    BigDecimal deficit = avgCount.subtract(under.getCount());
                    BigDecimal transferQty = surplus.min(deficit);

                    if (transferQty.compareTo(BigDecimal.ONE) >= 0) {
                        ErpStockTransferSuggestionDO suggestion = ErpStockTransferSuggestionDO.builder()
                                .productId(product.getId())
                                .fromWarehouseId(over.getWarehouseId())
                                .toWarehouseId(under.getWarehouseId())
                                .suggestedQuantity(transferQty.setScale(0, RoundingMode.DOWN))
                                .fromStock(over.getCount())
                                .toStock(under.getCount())
                                .reason("仓库库存不均衡，调出仓库库存 " + over.getCount() +
                                        "，调入仓库库存 " + under.getCount() +
                                        "，均值 " + avgCount.setScale(0, RoundingMode.HALF_UP))
                                .status(0)
                                .build();
                        transferSuggestionMapper.insert(suggestion);
                    }
                }
            }
        }
    }

    @Override
    public List<ErpStockTransferSuggestionDO> getPendingSuggestions() {
        return transferSuggestionMapper.selectPendingList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptSuggestion(Long id) {
        ErpStockTransferSuggestionDO suggestion = transferSuggestionMapper.selectById(id);
        if (suggestion == null || suggestion.getStatus() != 0) {
            return;
        }
        // 标记为已采纳
        transferSuggestionMapper.updateById(
                ErpStockTransferSuggestionDO.builder().id(id).status(1).build());

        // 自动创建调拨单
        ErpStockMoveSaveReqVO moveReqVO = new ErpStockMoveSaveReqVO();
        moveReqVO.setMoveTime(LocalDateTime.now());
        moveReqVO.setRemark("智能调拨建议自动生成（建议ID: " + id + "）");

        ErpStockMoveSaveReqVO.Item moveItem = new ErpStockMoveSaveReqVO.Item();
        moveItem.setFromWarehouseId(suggestion.getFromWarehouseId());
        moveItem.setToWarehouseId(suggestion.getToWarehouseId());
        moveItem.setProductId(suggestion.getProductId());
        moveItem.setCount(suggestion.getSuggestedQuantity());
        moveReqVO.setItems(Collections.singletonList(moveItem));

        try {
            stockMoveService.createStockMove(moveReqVO);
        } catch (Exception e) {
            log.error("[acceptSuggestion][建议ID({})自动创建调拨单失败]", id, e);
            throw e;
        }
    }

    @Override
    public void ignoreSuggestion(Long id) {
        ErpStockTransferSuggestionDO suggestion = transferSuggestionMapper.selectById(id);
        if (suggestion == null || suggestion.getStatus() != 0) {
            return;
        }
        transferSuggestionMapper.updateById(
                ErpStockTransferSuggestionDO.builder().id(id).status(2).build());
    }

}
