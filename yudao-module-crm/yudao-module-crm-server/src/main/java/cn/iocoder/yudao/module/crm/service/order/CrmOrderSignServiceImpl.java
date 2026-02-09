package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign.CrmOrderSignPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign.CrmOrderSignSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderSignDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmOrderMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmOrderSignMapper;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

/**
 * CRM 订单签收 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmOrderSignServiceImpl implements CrmOrderSignService {

    @Resource
    private CrmOrderSignMapper orderSignMapper;
    @Resource
    private CrmOrderMapper orderMapper;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrderSign(CrmOrderSignSaveReqVO createReqVO) {
        // 1. 校验订单存在
        CrmOrderDO order = validateOrderExists(createReqVO.getOrderId());

        // 2. 插入签收记录
        CrmOrderSignDO orderSign = BeanUtils.toBean(createReqVO, CrmOrderSignDO.class);
        orderSign.setOrderNo(order.getNo());
        orderSign.setSignStatus(1); // 待签收
        // 从订单获取联系信息
        if (orderSign.getContactName() == null) {
            orderSign.setContactName(order.getContactName());
        }
        if (orderSign.getContactMobile() == null) {
            orderSign.setContactMobile(order.getContactMobile());
        }
        if (orderSign.getDeliveryAddress() == null) {
            orderSign.setDeliveryAddress(order.getDeliveryAddress());
        }
        orderSignMapper.insert(orderSign);

        // 3. 更新订单状态为待签收
        orderMapper.updateById(new CrmOrderDO().setId(order.getId()).setStatus(3));

        return orderSign.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderSign(CrmOrderSignSaveReqVO updateReqVO) {
        // 1. 校验签收记录存在
        CrmOrderSignDO oldSign = validateOrderSignExists(updateReqVO.getId());
        // 只有待签收状态才能修改
        if (!oldSign.getSignStatus().equals(1)) {
            throw exception(CONTRACT_UPDATE_FAIL_NOT_DRAFT);
        }

        // 2. 更新签收记录
        CrmOrderSignDO updateSign = BeanUtils.toBean(updateReqVO, CrmOrderSignDO.class);
        orderSignMapper.updateById(updateSign);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrderSign(Long id) {
        // 1. 校验签收记录存在
        CrmOrderSignDO orderSign = validateOrderSignExists(id);
        // 只有待签收状态才能删除
        if (!orderSign.getSignStatus().equals(1)) {
            throw exception(CONTRACT_DELETE_FAIL);
        }

        // 2. 删除签收记录
        orderSignMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmSign(Long id, String signImages, String signRemark, Long userId) {
        // 1. 校验签收记录存在
        CrmOrderSignDO orderSign = validateOrderSignExists(id);
        // 只有待签收状态才能确认签收
        if (!orderSign.getSignStatus().equals(1)) {
            throw exception(CONTRACT_UPDATE_AUDIT_STATUS_FAIL_NOT_PROCESS);
        }

        // 2. 获取签收人信息
        AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
        String signUserName = user != null ? user.getNickname() : null;

        // 3. 更新签收记录状态
        CrmOrderSignDO updateSign = new CrmOrderSignDO()
                .setId(id)
                .setSignStatus(2) // 已签收
                .setSignUserId(userId)
                .setSignUserName(signUserName)
                .setSignTime(LocalDateTime.now())
                .setSignImages(signImages)
                .setSignRemark(signRemark);
        orderSignMapper.updateById(updateSign);

        // 4. 更新订单状态为已签收
        orderMapper.updateById(new CrmOrderDO().setId(orderSign.getOrderId()).setStatus(4));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectSign(Long id, String signRemark, Long userId) {
        // 1. 校验签收记录存在
        CrmOrderSignDO orderSign = validateOrderSignExists(id);
        // 只有待签收状态才能拒收
        if (!orderSign.getSignStatus().equals(1)) {
            throw exception(CONTRACT_UPDATE_AUDIT_STATUS_FAIL_NOT_PROCESS);
        }

        // 2. 获取操作人信息
        AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
        String signUserName = user != null ? user.getNickname() : null;

        // 3. 更新签收记录状态
        CrmOrderSignDO updateSign = new CrmOrderSignDO()
                .setId(id)
                .setSignStatus(3) // 已拒收
                .setSignUserId(userId)
                .setSignUserName(signUserName)
                .setSignTime(LocalDateTime.now())
                .setSignRemark(signRemark);
        orderSignMapper.updateById(updateSign);

        // 4. 更新订单状态（可根据业务需求调整）
        orderMapper.updateById(new CrmOrderDO().setId(orderSign.getOrderId()).setStatus(5)); // 退货中
    }

    @Override
    public CrmOrderSignDO getOrderSign(Long id) {
        return orderSignMapper.selectById(id);
    }

    @Override
    public List<CrmOrderSignDO> getOrderSignList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return orderSignMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmOrderSignDO> getOrderSignPage(CrmOrderSignPageReqVO pageReqVO) {
        return orderSignMapper.selectPage(pageReqVO);
    }

    @Override
    public CrmOrderSignDO getOrderSignByOrderId(Long orderId) {
        return orderSignMapper.selectByOrderId(orderId);
    }

    @Override
    public List<CrmOrderSignDO> getOrderSignListByOrderId(Long orderId) {
        return orderSignMapper.selectListByOrderId(orderId);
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
     * 校验签收记录存在
     */
    private CrmOrderSignDO validateOrderSignExists(Long id) {
        CrmOrderSignDO orderSign = orderSignMapper.selectById(id);
        if (orderSign == null) {
            throw exception(CONTRACT_NOT_EXISTS);
        }
        return orderSign;
    }

}
