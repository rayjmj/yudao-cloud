package cn.iocoder.yudao.module.system.service.sign;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.api.sign.event.ElectronicSignStatusEvent;
import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRecordDO;
import cn.iocoder.yudao.module.system.dal.mysql.sign.ElectronicSignRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * 电子签署记录 Service 实现类
 */
@Service
@Validated
public class ElectronicSignServiceImpl implements ElectronicSignService {

    @Resource
    private ElectronicSignRecordMapper signRecordMapper;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    @Override
    public Long createSignFlow(String bizType, Long bizId, String documentUrl) {
        ElectronicSignRecordDO record = ElectronicSignRecordDO.builder()
                .bizType(bizType)
                .bizId(bizId)
                .documentUrl(documentUrl)
                .provider("esign")
                .status(0) // 待签署
                .build();
        signRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public Long createSignRecord(ElectronicSignRecordDO record) {
        if (record.getStatus() == null) {
            record.setStatus(0);
        }
        if (record.getProvider() == null) {
            record.setProvider("esign");
        }
        signRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public void updateSignRecord(ElectronicSignRecordDO record) {
        validateSignRecordExists(record.getId());
        signRecordMapper.updateById(record);
    }

    @Override
    public void signDocument(Long id, Long userId) {
        ElectronicSignRecordDO record = validateSignRecordExists(id);
        if (record.getStatus() != 0) {
            throw exception(new ErrorCode(400, "签署记录状态不是待签署，无法发起签署"));
        }
        signRecordMapper.updateById(ElectronicSignRecordDO.builder()
                .id(id)
                .status(1) // 签署中
                .build());
    }

    @Override
    public void completeSign(Long id, String signedUrl) {
        ElectronicSignRecordDO record = validateSignRecordExists(id);
        if (record.getStatus() != 1 && record.getStatus() != 0) {
            throw exception(new ErrorCode(400, "签署记录状态不正确，无法完成签署"));
        }
        signRecordMapper.updateById(ElectronicSignRecordDO.builder()
                .id(id)
                .status(2) // 已完成
                .signedUrl(signedUrl)
                .completeTime(LocalDateTime.now())
                .build());

        // 发布签署完成事件，通知业务模块回写状态
        publishSignStatusEvent(record, 2, signedUrl);
    }

    @Override
    public ElectronicSignRecordDO getSignRecord(Long id) {
        return signRecordMapper.selectById(id);
    }

    @Override
    public ElectronicSignRecordDO getSignRecordByBiz(String bizType, Long bizId) {
        return signRecordMapper.selectByBizTypeAndBizId(bizType, bizId);
    }

    @Override
    public PageResult<ElectronicSignRecordDO> getSignRecordPage(PageParam pageParam, String bizType, Integer status) {
        return signRecordMapper.selectPage(pageParam, bizType, status);
    }

    @Override
    public void cancelSign(Long id) {
        ElectronicSignRecordDO record = validateSignRecordExists(id);
        if (record.getStatus() == 2) {
            throw exception(new ErrorCode(400, "签署已完成，无法撤回"));
        }
        signRecordMapper.updateById(ElectronicSignRecordDO.builder()
                .id(id)
                .status(4) // 已撤回
                .build());

        // 发布签署撤回事件
        publishSignStatusEvent(record, 4, null);
    }

    @Override
    public void rejectSign(Long id) {
        ElectronicSignRecordDO record = validateSignRecordExists(id);
        if (record.getStatus() == 2) {
            throw exception(new ErrorCode(400, "签署已完成，无法拒签"));
        }
        signRecordMapper.updateById(ElectronicSignRecordDO.builder()
                .id(id)
                .status(3) // 已拒签
                .build());

        // 发布拒签事件
        publishSignStatusEvent(record, 3, null);
    }

    @Override
    public ElectronicSignRecordDO getSignRecordByFlowId(String flowId) {
        return signRecordMapper.selectByFlowId(flowId);
    }

    @Override
    public void deleteSignRecord(Long id) {
        validateSignRecordExists(id);
        signRecordMapper.deleteById(id);
    }

    // ========== 私有方法 ==========

    private ElectronicSignRecordDO validateSignRecordExists(Long id) {
        ElectronicSignRecordDO record = signRecordMapper.selectById(id);
        if (record == null) {
            throw exception(new ErrorCode(400, "签署记录不存在"));
        }
        return record;
    }

    /**
     * 发布签署状态变更事件
     */
    private void publishSignStatusEvent(ElectronicSignRecordDO record, Integer status, String signedUrl) {
        ElectronicSignStatusEvent event = new ElectronicSignStatusEvent(this);
        event.setId(record.getId());
        event.setBizType(record.getBizType());
        event.setBizId(record.getBizId());
        event.setStatus(status);
        event.setSignedUrl(signedUrl);
        eventPublisher.publishEvent(event);
    }

}
