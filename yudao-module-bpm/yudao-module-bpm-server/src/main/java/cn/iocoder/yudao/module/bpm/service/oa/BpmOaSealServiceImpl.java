package cn.iocoder.yudao.module.bpm.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.api.task.BpmProcessInstanceApi;
import cn.iocoder.yudao.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaSealDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.oa.BpmOaSealMapper;
import cn.iocoder.yudao.module.bpm.dal.redis.no.BpmNoRedisDAO;
import cn.iocoder.yudao.module.bpm.enums.task.BpmTaskStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class BpmOaSealServiceImpl implements BpmOaSealService {

    public static final String PROCESS_KEY = "oa_seal";

    /** 草稿状态 */
    private static final int STATUS_DRAFT = BpmTaskStatusEnum.NOT_START.getStatus();
    /** 驳回状态 */
    private static final int STATUS_REJECT = BpmTaskStatusEnum.REJECT.getStatus();

    @Resource
    private BpmOaSealMapper sealMapper;
    @Resource
    private BpmProcessInstanceApi processInstanceApi;
    @Resource
    private BpmNoRedisDAO noRedisDAO;

    @Override
    public Long createSeal(BpmOaSealDO seal) {
        // 自动生成申请单号（Redis 原子递增，并发安全）
        seal.setRequestNo(noRedisDAO.generate(BpmNoRedisDAO.SEAL_NO_PREFIX));
        seal.setStatus(STATUS_DRAFT);
        sealMapper.insert(seal);
        return seal.getId();
    }

    @Override
    public void updateSeal(BpmOaSealDO seal) {
        BpmOaSealDO existing = sealMapper.selectById(seal.getId());
        if (existing == null) {
            throw exception(OA_SEAL_NOT_EXISTS);
        }
        // 只允许草稿/驳回状态修改
        if (existing.getStatus() != STATUS_DRAFT && existing.getStatus() != STATUS_REJECT) {
            throw exception(OA_SEAL_STATUS_NOT_ALLOW);
        }
        sealMapper.updateById(seal);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitSeal(Long id, Long userId) {
        BpmOaSealDO seal = sealMapper.selectById(id);
        if (seal == null) {
            throw exception(OA_SEAL_NOT_EXISTS);
        }
        // 幂等：已提交过则跳过
        if (seal.getProcessInstanceId() != null
                && BpmTaskStatusEnum.RUNNING.getStatus().equals(seal.getStatus())) {
            return;
        }
        // 发起 BPM 流程
        Map<String, Object> processInstanceVariables = new HashMap<>();
        processInstanceVariables.put("sealType", seal.getSealType());
        processInstanceVariables.put("copies", seal.getCopies());
        String processInstanceId = processInstanceApi.createProcessInstance(userId,
                new BpmProcessInstanceCreateReqDTO()
                        .setProcessDefinitionKey(PROCESS_KEY)
                        .setVariables(processInstanceVariables)
                        .setBusinessKey(String.valueOf(seal.getId()))
        ).getCheckedData();
        // 更新状态为审批中
        sealMapper.updateById(new BpmOaSealDO()
                .setId(id)
                .setProcessInstanceId(processInstanceId)
                .setStatus(BpmTaskStatusEnum.RUNNING.getStatus()));
    }

    @Override
    public void updateSealStatus(Long id, Integer status) {
        BpmOaSealDO seal = sealMapper.selectById(id);
        if (seal == null) {
            throw exception(OA_SEAL_NOT_EXISTS);
        }
        sealMapper.updateById(new BpmOaSealDO().setId(id).setStatus(status));
    }

    @Override
    public void deleteSeal(Long id) {
        BpmOaSealDO seal = sealMapper.selectById(id);
        if (seal == null) {
            throw exception(OA_SEAL_NOT_EXISTS);
        }
        // 只允许草稿状态删除
        if (seal.getStatus() != STATUS_DRAFT) {
            throw exception(OA_SEAL_STATUS_NOT_ALLOW);
        }
        sealMapper.deleteById(id);
    }

    @Override
    public BpmOaSealDO getSeal(Long id) {
        return sealMapper.selectById(id);
    }

    @Override
    public PageResult<BpmOaSealDO> getSealPage(Integer pageNo, Integer pageSize, Long userId, Integer status) {
        return sealMapper.selectPage(pageNo, pageSize, userId, status);
    }
}
