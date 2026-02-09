package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 云盘回收站查询 Request VO")
@Data
public class CloudRecycleReqVO {

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer spaceType;

    @Schema(description = "所属部门ID（部门空间时使用）", example = "10")
    private Long deptId;

}
