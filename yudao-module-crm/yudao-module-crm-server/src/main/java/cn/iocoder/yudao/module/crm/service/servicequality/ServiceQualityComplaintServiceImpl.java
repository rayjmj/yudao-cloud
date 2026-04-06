package cn.iocoder.yudao.module.crm.service.servicequality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceQualityComplaintPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceQualityComplaintSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.servicequality.ServiceQualityComplaintDO;
import cn.iocoder.yudao.module.crm.dal.mysql.servicequality.ServiceQualityComplaintMapper;
import cn.iocoder.yudao.module.erp.api.sale.ErpSaleReturnApi;
import cn.iocoder.yudao.module.erp.api.sale.dto.ErpSaleReturnCreateReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.QUALITY_COMPLAINT_NOT_EXISTS;

@Slf4j
@Service
@Validated
public class ServiceQualityComplaintServiceImpl implements ServiceQualityComplaintService {

    @Resource
    private ServiceQualityComplaintMapper complaintMapper;
    @Resource
    private ErpSaleReturnApi saleReturnApi;

    @Override
    public Long createComplaint(ServiceQualityComplaintSaveReqVO createReqVO) {
        ServiceQualityComplaintDO complaint = BeanUtils.toBean(createReqVO, ServiceQualityComplaintDO.class);
        // 生成投诉编号
        complaint.setComplaintNo("TS" + System.currentTimeMillis());
        if (complaint.getStatus() == null) {
            complaint.setStatus(0);
        }
        complaintMapper.insert(complaint);
        return complaint.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateComplaint(ServiceQualityComplaintSaveReqVO updateReqVO) {
        ServiceQualityComplaintDO oldComplaint = validateComplaintExists(updateReqVO.getId());
        ServiceQualityComplaintDO complaint = BeanUtils.toBean(updateReqVO, ServiceQualityComplaintDO.class);
        complaintMapper.updateById(complaint);

        // 投诉关闭时，根据处理结果触发后续业务
        if (complaint.getStatus() != null && complaint.getStatus() == 2 &&
            oldComplaint.getStatus() != 2 && complaint.getHandleResult() != null) {
            handleComplaintClosure(oldComplaint, updateReqVO);
        }
    }

    /**
     * 投诉关闭处理：换货/退款时自动创建 ERP 退货单
     *
     * @param complaint    原投诉记录（包含 productId, sourceId 等信息）
     * @param updateReqVO  更新请求（包含 returnCount, returnWarehouseId 等前端传入信息）
     */
    private void handleComplaintClosure(ServiceQualityComplaintDO complaint, ServiceQualityComplaintSaveReqVO updateReqVO) {
        Integer handleResult = updateReqVO.getHandleResult() != null ? updateReqVO.getHandleResult() : complaint.getHandleResult();
        if (handleResult == null || (handleResult != 1 && handleResult != 2)) {
            return; // 非换货/退款，无需创建退货单
        }

        // 1. 确定退货数量：优先使用前端传入的，否则默认 1
        BigDecimal returnCount = updateReqVO.getReturnCount();
        if (returnCount == null || returnCount.compareTo(BigDecimal.ZERO) <= 0) {
            returnCount = BigDecimal.ONE;
            log.warn("[handleComplaintClosure][投诉ID({})未传入退货数量，默认退货1件]", complaint.getId());
        }

        // 2. 构建退货请求
        ErpSaleReturnCreateReqDTO reqDTO = new ErpSaleReturnCreateReqDTO();
        reqDTO.setCustomerId(complaint.getSourceId());
        reqDTO.setReturnTime(LocalDateTime.now());
        reqDTO.setComplaintId(complaint.getId());
        reqDTO.setRemark("投诉单" + complaint.getComplaintNo() + "处理-" + (handleResult == 1 ? "换货" : "退款"));

        ErpSaleReturnCreateReqDTO.Item item = new ErpSaleReturnCreateReqDTO.Item();
        item.setProductId(complaint.getProductId());
        item.setCount(returnCount);
        item.setWarehouseId(updateReqVO.getReturnWarehouseId()); // 可为 null，由 ERP 端处理
        reqDTO.setItems(Collections.singletonList(item));

        // 3. 调用 ERP API，失败时记录日志但不阻断投诉关闭
        try {
            Long returnId = saleReturnApi.createSaleReturnFromComplaint(reqDTO).getCheckedData();
            complaintMapper.updateById(new ServiceQualityComplaintDO().setId(complaint.getId()).setErpReturnId(returnId));
        } catch (Exception e) {
            log.error("[handleComplaintClosure][投诉ID({})创建ERP退货单失败，后续可通过补偿机制重试]", complaint.getId(), e);
            // 不抛异常，允许投诉关闭成功，退货单可后续补建
        }
    }

    @Override
    public void deleteComplaint(Long id) {
        validateComplaintExists(id);
        complaintMapper.deleteById(id);
    }

    @Override
    public ServiceQualityComplaintDO getComplaint(Long id) {
        return complaintMapper.selectById(id);
    }

    @Override
    public PageResult<ServiceQualityComplaintDO> getComplaintPage(ServiceQualityComplaintPageReqVO pageReqVO) {
        return complaintMapper.selectPage(pageReqVO);
    }

    private ServiceQualityComplaintDO validateComplaintExists(Long id) {
        ServiceQualityComplaintDO complaint = complaintMapper.selectById(id);
        if (complaint == null) {
            throw exception(QUALITY_COMPLAINT_NOT_EXISTS);
        }
        return complaint;
    }

    /**
     * 合法的投诉状态值：0-新建 1-调查中 2-处理中 3-待回访 4-已关闭
     */
    private static final List<Integer> VALID_COMPLAINT_STATUSES = Arrays.asList(0, 1, 2, 3, 4);

    @Override
    public void updateComplaintStatus(Long id, Integer status) {
        // 1. 校验投诉存在
        validateComplaintExists(id);
        // 2. 校验状态合法
        if (!VALID_COMPLAINT_STATUSES.contains(status)) {
            throw new IllegalArgumentException("质量投诉状态(" + status + ")不合法，合法值：0-新建 1-调查中 2-处理中 3-待回访 4-已关闭");
        }
        // 3. 更新状态
        ServiceQualityComplaintDO update = new ServiceQualityComplaintDO();
        update.setId(id);
        update.setStatus(status);
        complaintMapper.updateById(update);
    }

}
