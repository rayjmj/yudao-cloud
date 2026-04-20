package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportPermissionDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "报表权限 Response VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class LreportPermissionRespVO extends LreportPermissionDO {

    @Schema(description = "授权对象名称（用户昵称 / 角色名 / 部门名）")
    private String subjectName;
}
