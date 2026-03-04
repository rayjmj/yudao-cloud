package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - DataEase 映射检查响应 VO")
@Data
public class DataEaseMappingCheckRespVO {
    private Integer deptTotal;
    private Integer deptMapped;
    private Integer deptUnmapped;
    private Integer roleTotal;
    private Integer roleMapped;
    private Integer roleUnmapped;
    private List<Long> sampleUnmappedDeptIds;
    private List<Long> sampleUnmappedRoleIds;
}
