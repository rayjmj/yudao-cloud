package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseDataFilterDO;
import cn.iocoder.yudao.module.system.dal.mysql.dataease.DataEaseDataFilterMapper;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseDataFilterService;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseDataFilterReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DataEase 数据权限过滤配置（优先读库，库无则回退 yaml）
 */
@Service
@Slf4j
public class DataEaseDataFilterServiceImpl implements DataEaseDataFilterService {

    @Resource
    private DataEaseDataFilterMapper dataEaseDataFilterMapper;
    @Resource
    private DataEaseProperties dataEaseProperties;

    @Override
    public DataEaseDataFilterReqDTO resolveDataFilter() {
        List<DataEaseDataFilterDO> list = dataEaseDataFilterMapper.selectList();
        DataEaseDataFilterDO db = list != null && !list.isEmpty() ? list.get(0) : null;
        if (db != null && hasAnyVariableId(db)) {
            DataEaseDataFilterReqDTO dto = new DataEaseDataFilterReqDTO();
            dto.setEnabled(Boolean.TRUE.equals(db.getEnabled()));
            dto.setDeptIdVariableId(blankToNull(db.getDeptIdVariableId()));
            dto.setDataScopeVariableId(blankToNull(db.getDataScopeVariableId()));
            dto.setDataScopeDeptIdsVariableId(blankToNull(db.getDataScopeDeptIdsVariableId()));
            dto.setUserIdVariableId(blankToNull(db.getUserIdVariableId()));
            if (dto.getDeptIdVariableId() != null || dto.getDataScopeVariableId() != null
                    || dto.getDataScopeDeptIdsVariableId() != null || dto.getUserIdVariableId() != null) {
                return dto;
            }
        }
        var df = dataEaseProperties.getDataFilter();
        if (df == null || !Boolean.TRUE.equals(df.getEnabled())) {
            return null;
        }
        DataEaseDataFilterReqDTO dto = new DataEaseDataFilterReqDTO();
        dto.setEnabled(true);
        dto.setDeptIdVariableId(blankToNull(df.getDeptIdVariableId()));
        dto.setDataScopeVariableId(blankToNull(df.getDataScopeVariableId()));
        dto.setDataScopeDeptIdsVariableId(blankToNull(df.getDataScopeDeptIdsVariableId()));
        dto.setUserIdVariableId(blankToNull(df.getUserIdVariableId()));
        return dto;
    }

    @Override
    public void saveVariableIds(Map<String, String> createdIds) {
        if (createdIds == null || createdIds.isEmpty()) return;
        List<DataEaseDataFilterDO> list = dataEaseDataFilterMapper.selectList();
        DataEaseDataFilterDO row = list != null && !list.isEmpty() ? list.get(0) : null;
        if (row == null) {
            row = DataEaseDataFilterDO.builder()
                    .enabled(true)
                    .deptIdVariableId(createdIds.getOrDefault("dept_id", ""))
                    .dataScopeVariableId(createdIds.getOrDefault("data_scope", ""))
                    .dataScopeDeptIdsVariableId(createdIds.getOrDefault("data_scope_dept_ids", ""))
                    .userIdVariableId(createdIds.getOrDefault("user_id", ""))
                    .build();
            dataEaseDataFilterMapper.insert(row);
        } else {
            DataEaseDataFilterDO update = new DataEaseDataFilterDO();
            update.setId(row.getId());
            if (createdIds.containsKey("dept_id") && createdIds.get("dept_id") != null) {
                update.setDeptIdVariableId(createdIds.get("dept_id"));
            }
            if (createdIds.containsKey("data_scope") && createdIds.get("data_scope") != null) {
                update.setDataScopeVariableId(createdIds.get("data_scope"));
            }
            if (createdIds.containsKey("data_scope_dept_ids") && createdIds.get("data_scope_dept_ids") != null) {
                update.setDataScopeDeptIdsVariableId(createdIds.get("data_scope_dept_ids"));
            }
            if (createdIds.containsKey("user_id") && createdIds.get("user_id") != null) {
                update.setUserIdVariableId(createdIds.get("user_id"));
            }
            if (update.getDeptIdVariableId() != null || update.getDataScopeVariableId() != null
                    || update.getDataScopeDeptIdsVariableId() != null || update.getUserIdVariableId() != null) {
                update.setEnabled(true);
                dataEaseDataFilterMapper.updateById(update);
            }
        }
    }

    @Override
    public Map<String, String> getVariableIdsMap() {
        List<DataEaseDataFilterDO> list = dataEaseDataFilterMapper.selectList();
        DataEaseDataFilterDO db = list != null && !list.isEmpty() ? list.get(0) : null;
        Map<String, String> m = new HashMap<>();
        if (db == null) return m;
        if (StrUtil.isNotBlank(db.getDeptIdVariableId())) m.put("dept_id", db.getDeptIdVariableId().trim());
        if (StrUtil.isNotBlank(db.getDataScopeVariableId())) m.put("data_scope", db.getDataScopeVariableId().trim());
        if (StrUtil.isNotBlank(db.getDataScopeDeptIdsVariableId())) m.put("data_scope_dept_ids", db.getDataScopeDeptIdsVariableId().trim());
        if (StrUtil.isNotBlank(db.getUserIdVariableId())) m.put("user_id", db.getUserIdVariableId().trim());
        return m;
    }

    private boolean hasAnyVariableId(DataEaseDataFilterDO db) {
        return StrUtil.isNotBlank(db.getDeptIdVariableId()) || StrUtil.isNotBlank(db.getDataScopeVariableId())
                || StrUtil.isNotBlank(db.getDataScopeDeptIdsVariableId()) || StrUtil.isNotBlank(db.getUserIdVariableId());
    }

    private static String blankToNull(String s) {
        return StrUtil.isNotBlank(s) ? s.trim() : null;
    }
}
