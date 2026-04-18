package cn.iocoder.yudao.module.databi.controller.admin.alert.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 告警规则分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class AlertRulePageReqVO extends PageParam {

    @Schema(description = "规则名称，模糊匹配", example = "库存不足")
    private String name;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

}
