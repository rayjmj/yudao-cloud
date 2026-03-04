package cn.iocoder.yudao.module.system.service.dataease;

public interface DataEaseAuditService {

    void record(String eventType, String detail);
}
