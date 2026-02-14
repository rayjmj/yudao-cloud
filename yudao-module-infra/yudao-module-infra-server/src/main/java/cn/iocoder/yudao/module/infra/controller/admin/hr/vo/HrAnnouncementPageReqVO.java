package cn.iocoder.yudao.module.infra.controller.admin.hr.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - HR 公告分页 Request VO")
@Data
public class HrAnnouncementPageReqVO extends PageParam {

    @Schema(description = "公告标题，模糊匹配")
    private String title;
    @Schema(description = "状态 0=关闭 1=开启")
    private Integer status;
}
