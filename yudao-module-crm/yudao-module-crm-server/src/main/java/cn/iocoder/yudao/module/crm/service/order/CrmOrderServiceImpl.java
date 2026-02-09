package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.order.CrmOrderPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.order.CrmOrderSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderProductDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmOrderMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmOrderProductMapper;
import cn.iocoder.yudao.module.crm.dal.redis.no.CrmNoRedisDAO;
import cn.iocoder.yudao.module.crm.service.customer.CrmCustomerService;
import cn.iocoder.yudao.module.crm.service.product.CrmProductService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

/**
 * CRM 订单 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmOrderServiceImpl implements CrmOrderService {

    /**
     * 订单编号前缀
     */
    private static final String ORDER_NO_PREFIX = "DD";

    @Resource
    private CrmOrderMapper orderMapper;
    @Resource
    private CrmOrderProductMapper orderProductMapper;

    @Resource
    private CrmNoRedisDAO noRedisDAO;

    @Resource
    private CrmCustomerService customerService;
    @Resource
    private CrmProductService productService;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(CrmOrderSaveReqVO createReqVO, Long userId) {
        // 1. 校验关联数据
        validateOrderForCreateOrUpdate(createReqVO);

        // 2. 生成订单编号
        String no = noRedisDAO.generate(ORDER_NO_PREFIX);

        // 3. 插入订单
        CrmOrderDO order = BeanUtils.toBean(createReqVO, CrmOrderDO.class);
        order.setNo(no);
        order.setStatus(1); // 已保存状态
        // 计算产品总金额
        BigDecimal totalProductPrice = calculateTotalProductPrice(createReqVO.getProducts());
        order.setTotalProductPrice(totalProductPrice);
        // 计算订单总金额（考虑折扣）
        BigDecimal discountPercent = ObjUtil.defaultIfNull(createReqVO.getDiscountPercent(), BigDecimal.valueOf(100));
        order.setTotalPrice(totalProductPrice.multiply(discountPercent).divide(BigDecimal.valueOf(100)));
        order.setUnpaidAmount(order.getTotalPrice());
        order.setPaidAmount(BigDecimal.ZERO);
        orderMapper.insert(order);

        // 4. 插入产品明细
        if (CollUtil.isNotEmpty(createReqVO.getProducts())) {
            List<CrmOrderProductDO> products = convertList(createReqVO.getProducts(), product -> {
                CrmOrderProductDO productDO = BeanUtils.toBean(product, CrmOrderProductDO.class);
                productDO.setOrderId(order.getId());
                // 计算总价
                BigDecimal orderPrice = ObjUtil.defaultIfNull(product.getOrderPrice(), product.getProductPrice());
                productDO.setOrderPrice(orderPrice);
                productDO.setTotalPrice(orderPrice.multiply(BigDecimal.valueOf(product.getCount())));
                return productDO;
            });
            orderProductMapper.insertBatch(products);
        }

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(CrmOrderSaveReqVO updateReqVO) {
        // 1. 校验订单存在
        CrmOrderDO oldOrder = validateOrderExists(updateReqVO.getId());
        // 只有已保存状态的订单才能修改
        if (!oldOrder.getStatus().equals(1)) {
            throw exception(CONTRACT_UPDATE_FAIL_NOT_DRAFT);
        }

        // 2. 校验关联数据
        validateOrderForCreateOrUpdate(updateReqVO);

        // 3. 更新订单
        CrmOrderDO order = BeanUtils.toBean(updateReqVO, CrmOrderDO.class);
        // 计算产品总金额
        BigDecimal totalProductPrice = calculateTotalProductPrice(updateReqVO.getProducts());
        order.setTotalProductPrice(totalProductPrice);
        // 计算订单总金额（考虑折扣）
        BigDecimal discountPercent = ObjUtil.defaultIfNull(updateReqVO.getDiscountPercent(), BigDecimal.valueOf(100));
        order.setTotalPrice(totalProductPrice.multiply(discountPercent).divide(BigDecimal.valueOf(100)));
        order.setUnpaidAmount(order.getTotalPrice().subtract(ObjUtil.defaultIfNull(oldOrder.getPaidAmount(), BigDecimal.ZERO)));
        orderMapper.updateById(order);

        // 4. 更新产品明细
        orderProductMapper.deleteByOrderId(order.getId());
        if (CollUtil.isNotEmpty(updateReqVO.getProducts())) {
            List<CrmOrderProductDO> products = convertList(updateReqVO.getProducts(), product -> {
                CrmOrderProductDO productDO = BeanUtils.toBean(product, CrmOrderProductDO.class);
                productDO.setOrderId(order.getId());
                BigDecimal orderPrice = ObjUtil.defaultIfNull(product.getOrderPrice(), product.getProductPrice());
                productDO.setOrderPrice(orderPrice);
                productDO.setTotalPrice(orderPrice.multiply(BigDecimal.valueOf(product.getCount())));
                return productDO;
            });
            orderProductMapper.insertBatch(products);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long id) {
        // 1. 校验订单存在
        CrmOrderDO order = validateOrderExists(id);
        // 只有已保存状态的订单才能删除
        if (!order.getStatus().equals(1)) {
            throw exception(CONTRACT_DELETE_FAIL);
        }

        // 2. 删除订单
        orderMapper.deleteById(id);

        // 3. 删除产品明细
        orderProductMapper.deleteByOrderId(id);
    }

    @Override
    public void submitOrder(Long id, Long userId) {
        // 1. 校验订单存在
        CrmOrderDO order = validateOrderExists(id);
        // 只有已保存状态的订单才能提交
        if (!order.getStatus().equals(1)) {
            throw exception(CONTRACT_SUBMIT_FAIL_NOT_DRAFT);
        }

        // 2. 更新订单状态为已提交
        orderMapper.updateById(new CrmOrderDO().setId(id).setStatus(2));
    }

    @Override
    public void auditOrder(Long id, Integer status, Long userId) {
        // 1. 校验订单存在
        CrmOrderDO order = validateOrderExists(id);
        // 只有已提交状态的订单才能审核
        if (!order.getStatus().equals(2)) {
            throw exception(CONTRACT_UPDATE_AUDIT_STATUS_FAIL_NOT_PROCESS);
        }

        // 2. 更新订单状态
        CrmOrderDO updateOrder = new CrmOrderDO()
                .setId(id)
                .setStatus(status)
                .setAuditUserId(userId)
                .setAuditTime(LocalDateTime.now());
        orderMapper.updateById(updateOrder);
    }

    @Override
    public void cancelOrder(Long id) {
        // 1. 校验订单存在
        CrmOrderDO order = validateOrderExists(id);

        // 2. 更新订单状态为已取消
        orderMapper.updateById(new CrmOrderDO().setId(id).setStatus(7));
    }

    @Override
    public CrmOrderDO getOrder(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public CrmOrderDO validateOrder(Long id) {
        return validateOrderExists(id);
    }

    @Override
    public List<CrmOrderDO> getOrderList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return orderMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmOrderDO> getOrderPage(CrmOrderPageReqVO pageReqVO) {
        return orderMapper.selectPage(pageReqVO);
    }

    @Override
    public Long getOrderCountByCustomerId(Long customerId) {
        return orderMapper.selectCountByCustomerId(customerId);
    }

    @Override
    public List<CrmOrderProductDO> getOrderProductListByOrderId(Long orderId) {
        return orderProductMapper.selectListByOrderId(orderId);
    }

    @Override
    public List<CrmOrderDO> getOrderListByCustomerId(Long customerId) {
        return orderMapper.selectListByCustomerId(customerId);
    }

    /**
     * 校验订单存在
     */
    private CrmOrderDO validateOrderExists(Long id) {
        CrmOrderDO order = orderMapper.selectById(id);
        if (order == null) {
            throw exception(CONTRACT_NOT_EXISTS);
        }
        return order;
    }

    /**
     * 校验订单创建/更新的数据
     */
    private void validateOrderForCreateOrUpdate(CrmOrderSaveReqVO reqVO) {
        // 校验客户存在
        customerService.validateCustomer(reqVO.getCustomerId());

        // 校验产品存在
        if (CollUtil.isNotEmpty(reqVO.getProducts())) {
            List<Long> productIds = convertList(reqVO.getProducts(), CrmOrderSaveReqVO.Product::getProductId);
            productService.validProductList(productIds);
        }
    }

    /**
     * 计算产品总金额
     */
    private BigDecimal calculateTotalProductPrice(List<CrmOrderSaveReqVO.Product> products) {
        if (CollUtil.isEmpty(products)) {
            return BigDecimal.ZERO;
        }
        return products.stream()
                .map(product -> {
                    BigDecimal price = ObjUtil.defaultIfNull(product.getOrderPrice(), product.getProductPrice());
                    return price.multiply(BigDecimal.valueOf(product.getCount()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
