package cn.iocoder.yudao.module.system.service.dataease.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * DataEase 同步结果
 */
@Data
public class DataEaseSyncRespDTO {

    /**
     * 同步类型：full / increment
     */
    private String syncType;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 用户同步数量（占位）
     */
    private Integer syncedUsers;

    /**
     * 角色同步数量（占位）
     */
    private Integer syncedRoles;

    /**
     * 部门同步数量（占位）
     */
    private Integer syncedDepts;

    /**
     * 结果描述
     */
    private String message;

    /**
     * 执行时间
     */
    private LocalDateTime executeTime;
}
