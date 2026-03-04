package cn.iocoder.yudao.module.system.service.dataease;

import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseSyncRespDTO;

import java.util.Map;

/**
 * DataEase 身份与权限同步 Service
 */
public interface DataEaseSyncService {

    /**
     * 全量同步（用户/角色/部门）。数据过滤变量从 yaml data-filter 配置读取
     */
    DataEaseSyncRespDTO fullSync();

    /**
     * 增量同步（预留）
     */
    DataEaseSyncRespDTO incrementalSync();

    /**
     * 配置检查
     */
    DataEaseSyncRespDTO checkIntegration();

    /**
     * 同步数据权限所需的 4 个系统变量到 DataEase（dept_id、data_scope、data_scope_dept_ids、user_id）
     */
    Map<String, Object> syncSystemVariables();
}
