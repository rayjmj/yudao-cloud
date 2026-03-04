package cn.iocoder.yudao.module.system.service.dataease.dto;

import lombok.Data;

/**
 * 数据权限过滤配置（由 Web/App 动态传入或从 yaml 读取）
 */
@Data
public class DataEaseDataFilterReqDTO {
    private Boolean enabled = true;
    private String deptIdVariableId;
    private String dataScopeVariableId;
    private String dataScopeDeptIdsVariableId;
    private String userIdVariableId;
}
