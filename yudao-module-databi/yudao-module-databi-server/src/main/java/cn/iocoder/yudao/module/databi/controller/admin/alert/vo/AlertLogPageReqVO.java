package cn.iocoder.yudao.module.databi.controller.admin.alert.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 告警日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class AlertLogPageReqVO extends PageParam {

    @Schema(description = "规则编号", example = "1024")
    private Long ruleId;

}
