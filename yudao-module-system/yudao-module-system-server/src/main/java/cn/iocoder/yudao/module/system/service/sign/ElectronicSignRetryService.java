package cn.iocoder.yudao.module.system.service.sign;

import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRecordDO;
import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRetryDO;
import cn.iocoder.yudao.module.system.dal.mysql.sign.ElectronicSignRecordMapper;
import cn.iocoder.yudao.module.system.dal.mysql.sign.ElectronicSignRetryMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ElectronicSignRetryService {

    @Resource
    private ElectronicSignRetryMapper retryMapper;
    @Resource
    private ElectronicSignRecordMapper signRecordMapper;

    public void createRetry(Long signRecordId, String bizType, Long bizId, String errorMsg) {
        ElectronicSignRetryDO retry = ElectronicSignRetryDO.builder()
                .signRecordId(signRecordId)
                .bizType(bizType)
                .bizId(bizId)
                .retryCount(0)
                .maxRetry(3)
                .status(0)
                .errorMsg(errorMsg)
                .nextRetryTime(LocalDateTime.now().plusMinutes(5))
                .build();
        retryMapper.insert(retry);
    }

    public void processPendingRetries() {
        List<ElectronicSignRetryDO> list = retryMapper.selectPendingList();
        for (ElectronicSignRetryDO retry : list) {
            try {
                retryMapper.updateById(ElectronicSignRetryDO.builder().id(retry.getId()).status(1).build());

                ElectronicSignRecordDO record = signRecordMapper.selectById(retry.getSignRecordId());
                // TODO: 调用第三方签署平台重新发起

                retryMapper.updateById(ElectronicSignRetryDO.builder().id(retry.getId()).status(2).build());
            } catch (Exception e) {
                int newRetryCount = retry.getRetryCount() + 1;
                if (newRetryCount >= retry.getMaxRetry()) {
                    retryMapper.updateById(ElectronicSignRetryDO.builder().id(retry.getId()).status(3).errorMsg(e.getMessage()).build());
                } else {
                    retryMapper.updateById(ElectronicSignRetryDO.builder()
                            .id(retry.getId()).status(0).retryCount(newRetryCount)
                            .errorMsg(e.getMessage()).nextRetryTime(LocalDateTime.now().plusMinutes(5 * newRetryCount)).build());
                }
            }
        }
    }

}
