package cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 数据源访问控制 Response VO")
@Data
public class AqDatasourceAccessRespVO {

    @Schema(description = "授权主体类型: 0=全部用户 1=指定用户 2=指定角色 3=指定部门")
    private Integer subjectType;

    @Schema(description = "授权主体ID列表")
    private List<Long> subjectIds;

}
