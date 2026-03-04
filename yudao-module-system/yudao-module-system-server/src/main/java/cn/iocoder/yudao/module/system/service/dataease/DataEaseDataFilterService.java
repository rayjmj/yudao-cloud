package cn.iocoder.yudao.module.system.service.dataease;

import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseDataFilterReqDTO;

import java.util.Map;

/**
 * DataEase 数据权限过滤配置（存库，同步系统变量后自动写入）
 */
public interface DataEaseDataFilterService {

    /**
     * 获取数据过滤配置。优先读库，库无有效配置时回退 yaml
     */
    DataEaseDataFilterReqDTO resolveDataFilter();

    /**
     * 保存/合并系统变量 ID 到库。同步系统变量创建成功后调用
     */
    void saveVariableIds(Map<String, String> createdIds);

    /**
     * 获取数据库中的变量 ID 映射（用于补齐变量值）。key: dept_id/data_scope/data_scope_dept_ids/user_id
     */
    Map<String, String> getVariableIdsMap();
}
