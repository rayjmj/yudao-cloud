package cn.iocoder.yudao.module.system.service.dataease;

import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseSysVariablesSyncReqVO;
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
     * 同步系统变量到 DataEase。支持自定义变量列表，reqVO 为 null 或 variables 为空时使用默认变量。
     */
    Map<String, Object> syncSystemVariables(DataEaseSysVariablesSyncReqVO reqVO);
}
