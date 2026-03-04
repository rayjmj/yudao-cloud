package cn.iocoder.yudao.module.system.service.dataease.dto;

import lombok.Data;

import java.util.List;

@Data
public class DataEaseMappingCheckRespDTO {
    private Integer deptTotal;
    private Integer deptMapped;
    private Integer deptUnmapped;
    private Integer roleTotal;
    private Integer roleMapped;
    private Integer roleUnmapped;
    private List<Long> sampleUnmappedDeptIds;
    private List<Long> sampleUnmappedRoleIds;
}
