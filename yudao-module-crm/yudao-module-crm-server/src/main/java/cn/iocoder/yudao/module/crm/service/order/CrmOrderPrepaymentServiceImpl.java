package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment.CrmOrderPrepaymentPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment.CrmOrderPrepaymentSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderPrepaymentDO;
import cn.iocoder.yudao.module.crm.dal.mysql.customer.CrmCustomerMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmOrderPrepaymentMapper;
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
 * CRM 预付款管理 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmOrderPrepaymentServiceImpl implements CrmOrderPrepaymentService {

    /**
     * 预付款单号前缀
     */
    private static final String PREPAYMENT_NO_PREFIX = "YF";

    @Resource
    private CrmOrderPrepaymentMapper orderPrepaymentMapper;
    @Resource
    private CrmCustomerMapper customerMapper;
    @Resource
    private CrmNoRedisDAO noRedisDAO;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrderPrepayment(CrmOrderPrepaymentSaveReqVO createReqVO) {
        // 1. 校验客户存在
        CrmCustomerDO customer = validateCustomerExists(createReqVO.getCustomerId());

        // 2. 插入预付款记录
        CrmOrderPrepaymentDO orderPrepayment = BeanUtils.toBean(createReqVO, CrmOrderPrepaymentDO.class);
        orderPrepayment.setPaymentNo(noRedisDAO.generate(PREPAYMENT_NO_PREFIX));
        orderPrepayment.setCustomerName(customer.getName());
        orderPrepayment.setStatus(1); // 待确认
        orderPrepayment.setUsedAmount(BigDecimal.ZERO);
        orderPrepayment.setBalanceAmount(createReqVO.getPaymentAmount());
        // 计算预留余额
        BigDecimal advanceAmount = createReqVO.getAdvanceAmount() != null ? createReqVO.getAdvanceAmount() : BigDecimal.ZERO;
        orderPrepayment.setRemainingAmount(advanceAmount.add(createReqVO.getPaymentAmount()));
        orderPrepaymentMapper.insert(orderPrepayment);

        return orderPrepayment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderPrepayment(CrmOrderPrepaymentSaveReqVO updateReqVO) {
        // 1. 校验预付款记录存在
        CrmOrderPrepaymentDO oldPrepayment = validateOrderPrepaymentExists(updateReqVO.getId());
        // 只有待确认状态才能修改
        if (!oldPrepayment.getStatus().equals(1)) {
            throw exception(CONTRACT_UPDATE_FAIL_NOT_DRAFT);
        }

        // 2. 更新预付款记录
        CrmOrderPrepaymentDO updatePrepayment = BeanUtils.toBean(updateReqVO, CrmOrderPrepaymentDO.class);
        updatePrepayment.setBalanceAmount(updateReqVO.getPaymentAmount());
        // 计算预留余额
        BigDecimal advanceAmount = updateReqVO.getAdvanceAmount() != null ? updateReqVO.getAdvanceAmount() : BigDecimal.ZERO;
        updatePrepayment.setRemainingAmount(advanceAmount.add(updateReqVO.getPaymentAmount()));
        orderPrepaymentMapper.updateById(updatePrepayment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrderPrepayment(Long id) {
        // 1. 校验预付款记录存在
        CrmOrderPrepaymentDO orderPrepayment = validateOrderPrepaymentExists(id);
        // 只有待确认状态才能删除
        if (!orderPrepayment.getStatus().equals(1)) {
            throw exception(CONTRACT_DELETE_FAIL);
        }

        // 2. 删除预付款记录
        orderPrepaymentMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPrepayment(Long id, Long userId) {
        // 1. 校验预付款记录存在
        CrmOrderPrepaymentDO orderPrepayment = validateOrderPrepaymentExists(id);
        // 只有待确认状态才能确认
        if (!orderPrepayment.getStatus().equals(1)) {
            throw exception(CONTRACT_UPDATE_AUDIT_STATUS_FAIL_NOT_PROCESS);
        }

        // 2. 获取确认人信息
        AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
        String confirmUserName = user != null ? user.getNickname() : null;

        // 3. 更新预付款状态
        CrmOrderPrepaymentDO updatePrepayment = new CrmOrderPrepaymentDO()
                .setId(id)
                .setStatus(2) // 已确认
                .setConfirmUserId(userId)
                .setConfirmUserName(confirmUserName)
                .setConfirmTime(LocalDateTime.now());
        orderPrepaymentMapper.updateById(updatePrepayment);
    }

    @Override
    public CrmOrderPrepaymentDO getOrderPrepayment(Long id) {
        return orderPrepaymentMapper.selectById(id);
    }

    @Override
    public List<CrmOrderPrepaymentDO> getOrderPrepaymentList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return orderPrepaymentMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmOrderPrepaymentDO> getOrderPrepaymentPage(CrmOrderPrepaymentPageReqVO pageReqVO) {
        return orderPrepaymentMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CrmOrderPrepaymentDO> getOrderPrepaymentListByCustomerId(Long customerId) {
        return orderPrepaymentMapper.selectListByCustomerId(customerId);
    }

    /**
     * 校验客户存在
     */
    private CrmCustomerDO validateCustomerExists(Long customerId) {
        CrmCustomerDO customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw exception(CUSTOMER_NOT_EXISTS);
        }
        return customer;
    }

    /**
     * 校验预付款记录存在
     */
    private CrmOrderPrepaymentDO validateOrderPrepaymentExists(Long id) {
        CrmOrderPrepaymentDO orderPrepayment = orderPrepaymentMapper.selectById(id);
        if (orderPrepayment == null) {
            throw exception(CONTRACT_NOT_EXISTS);
        }
        return orderPrepayment;
    }

}
