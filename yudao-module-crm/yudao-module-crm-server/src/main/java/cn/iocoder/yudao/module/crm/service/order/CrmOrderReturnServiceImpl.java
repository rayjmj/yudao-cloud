package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns.CrmOrderReturnPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns.CrmOrderReturnSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderReturnDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderReturnProductDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmOrderMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmOrderReturnMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmOrderReturnProductMapper;
import cn.iocoder.yudao.module.crm.dal.redis.no.CrmNoRedisDAO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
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
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

/**
 * CRM 退货管理 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmOrderReturnServiceImpl implements CrmOrderReturnService {

    /**
     * 退货单号前缀
     */
    private static final String RETURN_NO_PREFIX = "TH";

    @Resource
    private CrmOrderReturnMapper orderReturnMapper;
    @Resource
    private CrmOrderReturnProductMapper orderReturnProductMapper;
    @Resource
    private CrmOrderMapper orderMapper;
    @Resource
    private CrmNoRedisDAO noRedisDAO;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrderReturn(CrmOrderReturnSaveReqVO createReqVO) {
        // 1. 校验订单存在
        CrmOrderDO order = validateOrderExists(createReqVO.getOrderId());

        // 2. 计算退货金额
        BigDecimal returnAmount = calculateReturnAmount(createReqVO.getProducts());

        // 3. 插入退货单
        CrmOrderReturnDO orderReturn = BeanUtils.toBean(createReqVO, CrmOrderReturnDO.class);
        orderReturn.setReturnNo(noRedisDAO.generate(RETURN_NO_PREFIX));
        orderReturn.setOrderNo(order.getNo());
        orderReturn.setCustomerId(order.getCustomerId());
        orderReturn.setCustomerName(order.getCustomerName());
        orderReturn.setReturnAmount(returnAmount);
        orderReturn.setStatus(1); // 待提交
        orderReturnMapper.insert(orderReturn);

        // 4. 插入退货产品明细
        if (CollUtil.isNotEmpty(createReqVO.getProducts())) {
            insertReturnProducts(orderReturn.getId(), createReqVO.getProducts());
        }

        return orderReturn.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderReturn(CrmOrderReturnSaveReqVO updateReqVO) {
        // 1. 校验退货单存在
        CrmOrderReturnDO oldReturn = validateOrderReturnExists(updateReqVO.getId());
        // 只有待提交状态才能修改
        if (!oldReturn.getStatus().equals(1)) {
            throw exception(CONTRACT_UPDATE_FAIL_NOT_DRAFT);
        }

        // 2. 计算退货金额
        BigDecimal returnAmount = calculateReturnAmount(updateReqVO.getProducts());

        // 3. 更新退货单
        CrmOrderReturnDO updateReturn = BeanUtils.toBean(updateReqVO, CrmOrderReturnDO.class);
        updateReturn.setReturnAmount(returnAmount);
        orderReturnMapper.updateById(updateReturn);

        // 4. 更新退货产品明细
        orderReturnProductMapper.deleteByReturnId(updateReturn.getId());
        if (CollUtil.isNotEmpty(updateReqVO.getProducts())) {
            insertReturnProducts(updateReturn.getId(), updateReqVO.getProducts());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrderReturn(Long id) {
        // 1. 校验退货单存在
        CrmOrderReturnDO orderReturn = validateOrderReturnExists(id);
        // 只有待提交状态才能删除
        if (!orderReturn.getStatus().equals(1)) {
            throw exception(CONTRACT_DELETE_FAIL);
        }

        // 2. 删除退货单和产品明细
        orderReturnMapper.deleteById(id);
        orderReturnProductMapper.deleteByReturnId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitOrderReturn(Long id) {
        // 1. 校验退货单存在
        CrmOrderReturnDO orderReturn = validateOrderReturnExists(id);
        // 只有待提交状态才能提交
        if (!orderReturn.getStatus().equals(1)) {
            throw exception(CONTRACT_SUBMIT_FAIL_NOT_DRAFT);
        }

        // 2. 更新退货单状态为已提交
        CrmOrderReturnDO updateReturn = new CrmOrderReturnDO()
                .setId(id)
                .setStatus(2) // 已提交
                .setApplyTime(LocalDateTime.now());
        orderReturnMapper.updateById(updateReturn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOrderReturn(Long id, Integer status, String remark, Long userId) {
        // 1. 校验退货单存在
        CrmOrderReturnDO orderReturn = validateOrderReturnExists(id);
        // 只有已提交状态才能审核
        if (!orderReturn.getStatus().equals(2)) {
            throw exception(CONTRACT_UPDATE_AUDIT_STATUS_FAIL_NOT_PROCESS);
        }

        // 2. 获取审核人信息
        AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
        String auditUserName = user != null ? user.getNickname() : null;

        // 3. 更新退货单审核状态
        CrmOrderReturnDO updateReturn = new CrmOrderReturnDO()
                .setId(id)
                .setStatus(status) // 4=已审核通过, 6=已拒绝
                .setAuditUserId(userId)
                .setAuditUserName(auditUserName)
                .setAuditTime(LocalDateTime.now())
                .setAuditRemark(remark);
        orderReturnMapper.updateById(updateReturn);

        // 4. 如果审核通过，更新订单状态
        if (status.equals(4)) {
            orderMapper.updateById(new CrmOrderDO().setId(orderReturn.getOrderId()).setStatus(6)); // 已退货
        }
    }

    @Override
    public CrmOrderReturnDO getOrderReturn(Long id) {
        return orderReturnMapper.selectById(id);
    }

    @Override
    public List<CrmOrderReturnDO> getOrderReturnList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return orderReturnMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmOrderReturnDO> getOrderReturnPage(CrmOrderReturnPageReqVO pageReqVO) {
        return orderReturnMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CrmOrderReturnProductDO> getOrderReturnProductListByReturnId(Long returnId) {
        return orderReturnProductMapper.selectListByReturnId(returnId);
    }

    /**
     * 计算退货金额
     */
    private BigDecimal calculateReturnAmount(List<CrmOrderReturnSaveReqVO.Product> products) {
        if (CollUtil.isEmpty(products)) {
            return BigDecimal.ZERO;
        }
        return products.stream()
                .map(product -> {
                    BigDecimal price = product.getReturnPrice() != null ? product.getReturnPrice() : BigDecimal.ZERO;
                    Integer count = product.getReturnCount() != null ? product.getReturnCount() : 0;
                    return price.multiply(BigDecimal.valueOf(count));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 插入退货产品明细
     */
    private void insertReturnProducts(Long returnId, List<CrmOrderReturnSaveReqVO.Product> products) {
        List<CrmOrderReturnProductDO> productDOs = products.stream()
                .map(product -> {
                    CrmOrderReturnProductDO productDO = BeanUtils.toBean(product, CrmOrderReturnProductDO.class);
                    productDO.setReturnId(returnId);
                    // 计算退货总价
                    BigDecimal price = product.getReturnPrice() != null ? product.getReturnPrice() : BigDecimal.ZERO;
                    Integer count = product.getReturnCount() != null ? product.getReturnCount() : 0;
                    productDO.setReturnTotalPrice(price.multiply(BigDecimal.valueOf(count)));
                    return productDO;
                })
                .toList();
        orderReturnProductMapper.insertBatch(productDOs);
    }

    /**
     * 校验订单存在
     */
    private CrmOrderDO validateOrderExists(Long orderId) {
        CrmOrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            throw exception(CONTRACT_NOT_EXISTS);
        }
        return order;
    }

    /**
     * 校验退货单存在
     */
    private CrmOrderReturnDO validateOrderReturnExists(Long id) {
        CrmOrderReturnDO orderReturn = orderReturnMapper.selectById(id);
        if (orderReturn == null) {
            throw exception(CONTRACT_NOT_EXISTS);
        }
        return orderReturn;
    }

}
