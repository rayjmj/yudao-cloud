package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseAuditLogDO;
import cn.iocoder.yudao.module.system.dal.mysql.dataease.DataEaseAuditLogMapper;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseAuditService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DataEaseAuditServiceImpl implements DataEaseAuditService {

    @Resource
    private DataEaseAuditLogMapper dataEaseAuditLogMapper;

    @Override
    public void record(String eventType, String detail) {
        log.info("[DataEaseAudit] type={}, detail={}", eventType, detail);
        String safeDetail = StrUtil.blankToDefault(detail, "-");
        if (safeDetail.length() > 2000) {
            safeDetail = safeDetail.substring(0, 2000);
        }
        DataEaseAuditLogDO logDO = DataEaseAuditLogDO.builder()
                .eventType(StrUtil.blankToDefault(eventType, "unknown"))
                .detail(safeDetail)
                .build();
        dataEaseAuditLogMapper.insert(logDO);
    }
}
