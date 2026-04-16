package cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数嵌入式助手分页 Request VO")
@Data
public class AqEmbeddedPageReqVO extends PageParam {

    @Schema(description = "助手名称", example = "客服助手")
    private String name;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
